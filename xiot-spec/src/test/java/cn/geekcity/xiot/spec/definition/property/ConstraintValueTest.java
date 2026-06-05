package cn.geekcity.xiot.spec.definition.property;

import cn.geekcity.xiot.spec.definition.property.data.value.Vstring;
import org.junit.Assert;
import org.junit.Test;
import org.junit.function.ThrowingRunnable;

public class ConstraintValueTest {

    @Test
    public void testLength() {
        ValueLength<String> constraintValue = new ValueLength<>(5, 5);
        Assert.assertEquals(5L, (long) constraintValue.fixedLength());
        Assert.assertTrue(constraintValue.validate(new Vstring("hello")));
        Assert.assertFalse(constraintValue.validate(new Vstring("hello world")));

        constraintValue = new ValueLength<>(0, 5);
        Assert.assertTrue(constraintValue.validate(new Vstring("")));
        Assert.assertTrue(constraintValue.validate(new Vstring("hello")));
        Assert.assertFalse(constraintValue.validate(new Vstring("hello world")));
        Assert.assertEquals(2, constraintValue.toList().size());
        Assert.assertEquals(0, (long) constraintValue.toList().get(0));
        Assert.assertEquals(5, (long) constraintValue.toList().get(1));

        // expect IllegalArgumentException
        Assert.assertThrows(IllegalArgumentException.class, new ThrowingRunnable() {
            @Override
            public void run() throws Throwable {
                new ValueLength<>(1, null);
            }
        });
        Assert.assertThrows(IllegalArgumentException.class, new ThrowingRunnable() {
            @Override
            public void run() throws Throwable {
                new ValueLength<>(-1, 1);
            }
        });
        Assert.assertThrows(IllegalArgumentException.class, new ThrowingRunnable() {
            @Override
            public void run() throws Throwable {
                new ValueLength<>(0, 0);
            }
        });
        Assert.assertThrows(IllegalArgumentException.class, new ThrowingRunnable() {
            @Override
            public void run() throws Throwable {
                new ValueLength<>(2, 1);
            }
        });
    }
}
