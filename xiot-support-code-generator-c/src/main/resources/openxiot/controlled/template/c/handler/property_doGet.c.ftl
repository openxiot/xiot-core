#include "${pv.id()}_doGet.h"
#include <tinycore/json_object.h>
#include <tinycore/json_number.h>
#include <tinycore/json_string.h>
#include <tinycore/json_value.h>
#include <tinyspec/iot_typedef/product/product.h>
#include <tinyspec/iot_typedef/status/iot_status.h>
#include "impl/product_impl.h"

void ${pv.id()}_doGet(PropertyOperation *o, Product *product)
{
<#if pv.combination()>
    JsonObject *obj = JsonObject_New();
<#list pv.leafMembers() as m>
    JsonObject_PutValue(obj, "${m.iid()}", ${m.getValueExpr()});
</#list>
    o->value = JsonValue_NewObject(obj);
    o->status = IOT_STATUS_COMPLETED;
<#else>
    o->value = ${pv.getValueExpr()};
    if (o->value != NULL)
    {
        o->status = IOT_STATUS_COMPLETED;
    }
    else
    {
        o->status = IOT_STATUS_INTERNAL_ERROR;
    }
</#if>
}
