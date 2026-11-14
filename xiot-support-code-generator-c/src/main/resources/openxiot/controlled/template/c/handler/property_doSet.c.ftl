#include "${pv.id()}_doSet.h"
#include <tinycore/json_number.h>
#include <tinycore/json_string.h>
#include <tinycore/json_object.h>
#include <tinyspec/iot_typedef/product/product.h>
#include <tinyspec/iot_typedef/status/iot_status.h>
#include "impl/product_impl.h"

void ${pv.id()}_doSet(PropertyOperation *o, Product *product)
{
<#if pv.combination()>
<#list pv.leafMembers() as m>
    JsonValue *m${m.iid()} = JsonObject_GetValue(o->value->data.object, "${m.iid()}");
    if (m${m.iid()} != NULL)
    {
        ${m.implSetterId()}(${m.extractValueExpr("m" + m.iid())});
    }

</#list>
    o->status = IOT_STATUS_COMPLETED;
<#else>
    ${pv.setValueArgExpr()};
    o->status = IOT_STATUS_COMPLETED;
</#if>
}
