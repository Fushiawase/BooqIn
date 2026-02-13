package fr.uge.booqin.endpoint.rest;


import com.stripe.exception.StripeException;
import fr.uge.booqin.application.StripeService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentRestController {
  private final StripeService stripeService;

  public PaymentRestController(StripeService stripeService) {
    this.stripeService = stripeService;
  }

  @PostMapping("/stripeAuth")
  public ResponseEntity<URI> getPaymentLink(@NotBlank Map<String, Long> loaners,
                                            @NotBlank String returnUrl) throws StripeException {
    return ResponseEntity.ok(stripeService.createPaymentLink(loaners, returnUrl));
  }

}
