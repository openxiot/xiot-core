#include "${pv.id()}.h"
#include "product/iid/IID.h"
#include <tinycore/json_value.h>
#include <tinyspec/iot_typedef/device/property/constraint/value_range.h>
#include <tinyspec/iot_typedef/device/property/constraint/value_list.h>

Property * ${pv.id()}(void)
{
    Property *thiz = NULL;

    do
    {
        thiz = Property_NewInstance(${pv.iidMacro()}, "${svc.ns()}", "${pv.property.type().name()}", ${pv.typeCode()}, NULL, ${pv.format()}, ${pv.access()}, NONE);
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
        thiz->valueRange = ValueRange_New(${pv.minValue()}, ${pv.maxValue()}, ${pv.stepValue()});
        if (thiz->valueRange == NULL)
        {
            Property_Delete(thiz);
            thiz = NULL;
            break;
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
        if (RET_FAILED(ValueList_Put(thiz->valueList, ${v})))
        {
            Property_Delete(thiz);
            thiz = NULL;
            break;
        }

</#list>
</#if>
    } while (false);

    return thiz;
}
