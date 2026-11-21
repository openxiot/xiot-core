#include "${pv.id()}_doGet.h"
#include <tinycore/json_object.h>
#include <tinycore/json_number.h>
#include <tinycore/json_string.h>
#include <tinycore/json_value.h>
#include <tinyspec/typedef/product/product.h>
#include <tinyspec/typedef/status/iot_status.h>
#include "impl/product_impl.h"

void ${pv.id()}_doGet(PropertyOperation *o, Product *product)
{
    (void) product;

<#if pv.combination()>
    JsonObject *object = NULL;
    ${pv.structName()} value = ${pv.implGetterId()}();

    object = ${pv.structName()}_ToJsonObject(value);
    if (object == NULL)
    {
        o->status = IOT_STATUS_INTERNAL_ERROR;
        return;
    }

    o->value = JsonValue_NewObject(object);
    if (o->value == NULL)
    {
        JsonObject_Delete(object);
        o->status = IOT_STATUS_INTERNAL_ERROR;
        return;
    }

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
