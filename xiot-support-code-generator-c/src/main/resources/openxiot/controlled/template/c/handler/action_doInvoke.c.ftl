#include "${av.id()}_doInvoke.h"
#include <tinycore/json_array.h>
#include <tinycore/json_number.h>
#include <tinycore/json_string.h>
#include <tinycore/json_value.h>
#include <tinyspec/typedef/product/product.h>
#include <tinyspec/typedef/status/iot_status.h>
#include "impl/product_impl.h"

void ${av.id()}_doInvoke(ActionOperation *o, Product *product)
{
<#list av.inArgProps() as pv>
    JsonValue *v${pv?index} = JsonArray_GetValue(&o->in, ${pv?index});
    ${pv.implType()} in_${pv?index} = ${pv.extractValueExpr("v" + pv?index)};
</#list>
    <#if av.hasOut()>
    const ${av.implResultId()} *result = ${av.implInvokeId()}(${av.invokeCallArgs()});
    if (result != NULL)
    {
<#list av.outArgProps() as pv>
        JsonArray_AddValue(&o->out, ${pv.wrapValueExpr("result->" + pv.resultMemberName())});
</#list>
        ${av.implResultId()}_Delete((${av.implResultId()} *)result);
        o->status = IOT_STATUS_COMPLETED;
    }
    else
    {
        o->status = IOT_STATUS_INTERNAL_ERROR;
    }
    <#else>
    ${av.implInvokeId()}(${av.invokeCallArgs()});
    o->status = IOT_STATUS_COMPLETED;
    </#if>
}
