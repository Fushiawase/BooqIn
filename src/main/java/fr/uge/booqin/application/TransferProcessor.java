package fr.uge.booqin.application;

import com.stripe.exception.StripeException;
import com.stripe.model.Transfer;
import com.stripe.param.TransferCreateParams;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

@Component
public final class TransferProcessor {
  private int orderNumber = 0;

  private static final Logger logger = Logger.getLogger(TransferProcessor.class.getName());
  private final ConcurrentHashMap<String, Long> transferMap = new ConcurrentHashMap<>();

  public void updateTransferMap(String loaner, Long amount) {
    Objects.requireNonNull(loaner);
    Objects.requireNonNull(amount);
    transferMap.merge(loaner, amount, Long::sum);
  }

  private void processTransfer(String loaner, Long amount) {
    TransferCreateParams params =
      TransferCreateParams.builder()
        .setAmount(amount)
        .setCurrency("eur")
        .setDestination(loaner)
        .setTransferGroup("ORDER_" + orderNumber++)
        .build();
    try {
      System.out.println(Transfer.create(params));
    } catch (StripeException e) {
      logger.severe(e.getMessage());
      logger.severe("failed transfer for loaner " + loaner + " with amount " + amount);
    }
  }

  public void processAllTransfers() {
    if (transferMap.isEmpty()) return;
    transferMap.forEach(this::processTransfer);
    transferMap.clear();
  }


}
