package io.github.sparqlanything.engine.functions;

import org.apache.jena.sparql.function.FunctionEnvBase;
import org.apache.jena.sparql.util.Context;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/** #712: the default value of fx.onerror is warn. */
public class FXOnErrorDefaultTest {

	@Test
	public void defaultIsWarn() {
		assertEquals(FXBuilderFunction.OnError.WARN, FXBuilderFunction.DEFAULT);
	}

	@Test
	public void optionNotSetGivesWarn() {
		assertEquals(FXBuilderFunction.OnError.WARN, FXBuilderFunction.mode(new FunctionEnvBase(new Context())));
	}

	@Test
	public void noEnvironmentGivesWarn() {
		assertEquals(FXBuilderFunction.OnError.WARN, FXBuilderFunction.mode(null));
	}

	@Test
	public void unknownValueGivesWarn() {
		Context cxt = new Context();
		cxt.set(FXBuilderFunction.ONERROR, "nonsense");
		assertEquals(FXBuilderFunction.OnError.WARN, FXBuilderFunction.mode(new FunctionEnvBase(cxt)));
	}
}
