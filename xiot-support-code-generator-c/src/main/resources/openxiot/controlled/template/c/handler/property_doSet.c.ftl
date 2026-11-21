#include "${pv.id()}_doSet.h"
#include <tinycore/json_number.h>
#include <tinycore/json_string.h>
#include <tinycore/json_object.h>
#include <tinycore/json_value.h>
#include <tinyspec/typedef/product/product.h>
#include <tinyspec/typedef/status/iot_status.h>
#include "impl/product_impl.h"

void ${pv.id()}_doSet(PropertyOperation *o, Product *product)
{
    (void) product;

<#if pv.combination()>
    ${pv.structName()} value;

    memset(&value, 0, sizeof(value));

    if (o->value == NULL || o->value->type != JSON_OBJECT)
    {
        o->status = IOT_STATUS_PROPERTY_VALUE_INVALID;
        return;
    }

    if (RET_FAILED(${pv.structName()}_FromJsonObject(o->value->data.object, &value)))
    {
        o->status = IOT_STATUS_PROPERTY_VALUE_INVALID;
        return;
    }

    ${pv.implSetterId()}(value);
    o->status = IOT_STATUS_COMPLETED;
<#else>
    ${pv.setValueArgExpr()};
    o->status = IOT_STATUS_COMPLETED;
</#if>
}
