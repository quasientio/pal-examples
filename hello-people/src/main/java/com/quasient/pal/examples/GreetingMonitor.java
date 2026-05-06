package com.quasient.pal.examples;

import io.quasient.pal.common.lang.intercept.InterceptCallbackResponse;
import io.quasient.pal.common.lang.intercept.InterceptContext;

public class GreetingMonitor {
	public static InterceptCallbackResponse onGreet(InterceptContext ctx) {
		Object[] args = ctx.getArgs();
		String person = (args != null && args.length > 0) ? String.valueOf(args[0]) : "?";
		System.out.printf("[intercepted] greet → %s%n", person);
		return new InterceptCallbackResponse();
	}
}
