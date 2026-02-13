package fr.uge.booqin.application;

import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.Account;
import com.stripe.model.AccountLink;
import com.stripe.model.PaymentLink;
import com.stripe.model.Price;
import com.stripe.param.AccountCreateParams;
import com.stripe.param.AccountLinkCreateParams;
import com.stripe.param.PaymentLinkCreateParams;
import com.stripe.param.PriceCreateParams;
import fr.uge.booqin.data.user.DBUserService;
import fr.uge.booqin.security.StripeApiKey;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Logger;

@Service
public class StripeService {
  private static final Logger logger = Logger.getLogger(StripeService.class.getName());
  public static final int TRANSFER_INTERVAL_MILLIS = 60_000;
  private final Price defaultBookPrice;

  private final DBUserService dbUserService;

  private final TransferProcessor transferProcessor;

  public StripeService(DBUserService dbUserService, StripeApiKey stripeApiKey, TransferProcessor transferProcessor) throws StripeException {
    this.dbUserService = dbUserService;
    Stripe.apiKey = stripeApiKey.getKey();
    this.defaultBookPrice = Price.create(PriceCreateParams.builder()
      .setCurrency("eur")
      .setUnitAmount(600L)
      .setProductData(
        PriceCreateParams.ProductData.builder().setName("Livre").build()
      )
      .setNickname("Book price")
      .build());
    this.transferProcessor = transferProcessor;
  }


  private String createUserAccount() throws StripeException {
    AccountCreateParams params =
      AccountCreateParams.builder()
        .setCountry("FR")
        .setBusinessType(AccountCreateParams.BusinessType.INDIVIDUAL)
        .setBusinessProfile(
          AccountCreateParams.BusinessProfile.builder()
            .setProductDescription("Prêt de livres entre particuliers")
            .setMcc("5942")
            .build()
        )
        .setCapabilities(
          AccountCreateParams.Capabilities.builder()
            .setCardPayments(AccountCreateParams.Capabilities.CardPayments.builder().setRequested(true).build())
            .setTransfers(AccountCreateParams.Capabilities.Transfers.builder().setRequested(true).build())
            .build()
        )
        .setController(
          AccountCreateParams.Controller.builder()
            .setFees(
              AccountCreateParams.Controller.Fees.builder()
                .setPayer(AccountCreateParams.Controller.Fees.Payer.APPLICATION)
                .build()
            )
            .setLosses(
              AccountCreateParams.Controller.Losses.builder()
                .setPayments(AccountCreateParams.Controller.Losses.Payments.APPLICATION)
                .build()
            )
            .setStripeDashboard(
              AccountCreateParams.Controller.StripeDashboard.builder()
                .setType(AccountCreateParams.Controller.StripeDashboard.Type.EXPRESS)
                .build()
            )
            .build()
        )
        .build();
    return Account.create(params).getId();
  }

  public Optional<URI> createAccountOnBoardingLink(String username, String refreshUrl, String returnUrl) throws StripeException {

    var accountId = dbUserService.initOrGetStripeAccountId(username, () -> {
      try {
        return createUserAccount();
      } catch (StripeException e) {
        logger.severe("C'est pas censé péter");
        throw new RuntimeException("Aled");
      }
    });

    if (accountId.isEmpty()) {
      return Optional.empty();
    }

    AccountLinkCreateParams params =
      AccountLinkCreateParams.builder()
        .setAccount(accountId.orElseThrow())
        .setRefreshUrl(refreshUrl)
        .setReturnUrl(returnUrl)
        .setType(AccountLinkCreateParams.Type.ACCOUNT_ONBOARDING)
        .build();

    return Optional.of(URI.create(AccountLink.create(params).getUrl()));
  }



  private URI paymentLinkToStripeAccount(Long quantity, String returnUrl) throws StripeException {
    PaymentLinkCreateParams params =
      PaymentLinkCreateParams.builder()
        .addLineItem(
          PaymentLinkCreateParams.LineItem.builder()
            .setPrice(defaultBookPrice.getId())
            .setQuantity(quantity)
            .build()
        )
        .setAfterCompletion(
          PaymentLinkCreateParams.AfterCompletion.builder()
            .setRedirect(
              PaymentLinkCreateParams.AfterCompletion.Redirect.builder()
                .setUrl(returnUrl)
                .build()
            )
            .setType(
              PaymentLinkCreateParams.AfterCompletion.Type.REDIRECT
            )
            .build()
        )
        .build();

    return URI.create(PaymentLink.create(params).getUrl());
  }

  public URI createPaymentLink(Map<String, Long> loaners, String returnUrl) throws StripeException {
    var bookQuantity = loaners.values().stream().reduce(Long::sum).orElse(0L);
    registerTransfers(loaners);
    return paymentLinkToStripeAccount(bookQuantity, returnUrl);
  }

  private void registerTransfers(Map<String, Long> loaners) {
    loaners.forEach((loaner, bookAmount) -> transferProcessor.updateTransferMap(loaner, bookAmount * defaultBookPrice.getUnitAmount()));
  }
}
