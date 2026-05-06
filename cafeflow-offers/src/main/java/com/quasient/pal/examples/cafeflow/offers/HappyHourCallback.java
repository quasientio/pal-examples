package com.quasient.pal.examples.cafeflow.offers;

import io.quasient.pal.common.lang.intercept.InterceptCallbackResponse;
import io.quasient.pal.common.lang.intercept.InterceptContext;
import io.quasient.pal.common.lang.intercept.ProceedResult;

/**
 * Callback handler for a "Happy Hour" promotion that halves all menu item prices.
 *
 * <p>This class runs on a separate PAL peer and intercepts {@code MenuItem.getPrice()} calls on the
 * CafeFlow peer. Because {@code getPrice()} is the single source of truth for all price
 * calculations (sidebar total, order total, order cards, revenue stats), a single intercept here
 * propagates the discount through the entire application.
 *
 * <p>Usage:
 *
 * <pre>{@code
 * # Start the offers peer (no main class needed)
 * pal run -d localhost:2379 --name offers --zmq-rpc auto -cp target/classes
 *
 * # Apply the intercept bundle (with 1-hour TTL)
 * pal intercept apply -d localhost:2379 happy-hour.yaml
 * }</pre>
 */
public class HappyHourCallback {

  /**
   * Intercepts {@code MenuItem.getPrice()} and returns half the original price.
   *
   * @param ctx the intercept context providing access to the original method
   * @return an empty response (return value is set via the context)
   * @throws Exception if the original method throws
   */
  public static InterceptCallbackResponse halfPrice(InterceptContext ctx) throws Exception {
    ProceedResult result = ctx.proceed();
    double originalPrice = (double) result.getReturnValue();
    ctx.setReturnValue(originalPrice / 2.0);
    return new InterceptCallbackResponse();
  }
}
