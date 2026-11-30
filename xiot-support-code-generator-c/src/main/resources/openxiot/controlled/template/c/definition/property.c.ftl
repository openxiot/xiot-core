#include "${pv.id()}.h"
#include "product/iid/IID.h"
#include <tinycore/json_value.h>
#include <tinyspec/typedef/device/property/constraint/value_range.h>
#include <tinyspec/typedef/device/property/constraint/value_list.h>

Property * ${pv.id()}(void)
{
    Property *thiz = NULL;

    do
    {
        thiz = Property_NewInstance(${pv.iidMacro()}, "${svc.ns()}", "${pv.property.type().name()}", ${pv.typeCode()}, NULL, ${pv.format()}, ${pv.access()}, NULL);
        if (thiz == NULL)
        {
            break;
        }

<#if pv.stringKind() && pv.maxLength() gt 0>
        thiz->maxLength = ${pv.maxLength()};

</#if>
<#if pv.unit()?has_content>
        Property_SetUnit(thiz, "${pv.unit()}");

</#if>
<#if pv.constraintType() == "value-range">
        {
            JsonValue *min = ${pv.minValue()};
            JsonValue *max = ${pv.maxValue()};
            JsonValue *step = ${pv.stepValue()};

            /* ValueRange_New 深拷贝入参；原值由本函数负责释放 */
            thiz->valueRange = ValueRange_New(min, max, step);
            JsonValue_Delete(min);
            JsonValue_Delete(max);
            JsonValue_Delete(step);

            if (thiz->valueRange == NULL)
            {
                Property_Delete(thiz);
                thiz = NULL;
                break;
            }
        }

<#elseif pv.constraintType() == "value-list">
        thiz->valueList = ValueList_New();
        if (thiz->valueList == NULL)
        {
            Property_Delete(thiz);
            thiz = NULL;
            break;
        }

<#list pv.valueList() as v>
        {
            JsonValue *value = ${v};

            /* ValueList_Put 深拷贝入参；原值由本函数负责释放 */
            if (value == NULL || RET_FAILED(ValueList_Put(thiz->valueList, value)))
            {
                JsonValue_Delete(value);
                Property_Delete(thiz);
                thiz = NULL;
                break;
            }

            JsonValue_Delete(value);
        }

</#list>
</#if>
    } while (false);

    return thiz;
}
