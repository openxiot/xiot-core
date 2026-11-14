#include "${av.id()}_doInvoke.h"
#include <tinycore/json_array.h>
#include <tinycore/json_number.h>
#include <tinycore/json_string.h>
#include <tinycore/json_value.h>
#include <tinyspec/iot_typedef/product/product.h>
#include <tinyspec/iot_typedef/status/iot_status.h>
#include "impl/product_impl.h"

void ${av.id()}_doInvoke(ActionOperation *o, Product *product)
{
<#list av.inArgProps() as pv>
    JsonValue *v${pv?index} = JsonArray_GetValue(&o->in, ${pv?index});
    ${pv.implType()} in_${pv?index} = ${pv.extractValueExpr("v" + pv?index)};
</#list>
<#list av.outArgProps() as pv>
    ${pv.implType()} out_${pv?index};
</#list>
    <#if av.invokeCallArgs()?has_content>${av.implInvokeId()}(${av.invokeCallArgs()});<#else>${av.implInvokeId()}();</#if>
<#list av.outArgProps() as pv>
    JsonArray_AddValue(&o->out, ${pv.wrapValueExpr("out_" + pv?index)});
</#list>
    o->status = IOT_STATUS_COMPLETED;
}
