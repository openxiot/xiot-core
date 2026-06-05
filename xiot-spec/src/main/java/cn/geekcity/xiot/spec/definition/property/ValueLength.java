package cn.geekcity.xiot.spec.definition.property;

import cn.geekcity.xiot.spec.definition.property.data.DataValue;
import cn.geekcity.xiot.spec.definition.property.data.value.Vstring;

import java.util.ArrayList;
import java.util.List;

/**
 * 支持format为string类型的属性约束其最大長度、最小長度和固定長度；
 * <br>
 * 格式为: "value-length": [minLength, maxLength].
 * <br><br>
 * 举例两个场景：
 * <ol>
 *     <li>约束最小与最大长度："value-length": [0, 255]</li>
 *     <li>约束固定长度："value-length": [5,5]，最小长度与最大长度相同即为约束固定长度</li>
 * </ol>
 * <br>
 * 几个异常值如：
 * <ol>
 *     <li>"value-length": [0,0], 即必须设置最大与最小长度，否则无意义；</li>
 *     <li>"value-length": [1,0], 即设置了最小长度则必须设置最大长度；</li>
 *     <li>"value-length": [2,1], 即最小长度不能大于最大长度，错误；</li>
 * </ol>
 *
 * @param <T> Value 类型
 */
public class ValueLength<T> implements ConstraintValue<T> {
    private final Integer maxLength;
    private final Integer minLength;
    private Integer fixedLength;

    public ValueLength(Integer minLength, Integer maxLength) {
        if (minLength == null || minLength < 0) {
            throw new IllegalArgumentException("minLength invalid: " + minLength);
        }

        if (maxLength == null || maxLength <= 0) {
            throw new IllegalArgumentException("maxLength invalid: " + maxLength);
        }

        if (minLength > maxLength) {
            throw new IllegalArgumentException("check(min, max) failed, min: " + minLength + " max: "+ maxLength);
        } else if (minLength.equals(maxLength)) {
            fixedLength = minLength;
        }

        this.minLength = minLength;
        this.maxLength = maxLength;
    }

    @Override
    public boolean validate(DataValue<T> value) {
        if (value.getClass() != Vstring.class) {
            return false;
        }

        int valueLength = ((Vstring)value).rawValue().length();
        if (fixedLength != null) {
            return valueLength == this.fixedLength;
        }

        if (valueLength == minLength || valueLength == maxLength) {
            return true;
        }

        return valueLength > minLength && valueLength < maxLength;
    }

    public Integer maxLength() {
        return maxLength;
    }

    public Integer minLength() {
        return minLength;
    }

    public Integer fixedLength() {
        return fixedLength;
    }

    public List<Integer> toList() {
        return new ArrayList<Integer>(){{
            add(minLength);
            add(maxLength);
        }};
    }
}
