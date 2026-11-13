#include <tinycore/tiny_log.h>
#include <tinyspec/iot_typedef/product/product.h>
#include <tinyspec/iot_typedef/product/handler/property_handler.h>
#include <tinyspec/iot_typedef/status/iot_status.h>
#include "${svc.id()}_doSet.h"
#include "iid/IID.h"

<#list svc.properties as p>
<#if p.property.writable()>
static void ${p.id()}_doSet(PropertyOperation *o, Product *product)
{
    o->status = IOT_STATUS_COMPLETED;
    PropertyHandler_NotifySet(o, product);
}

</#if>
</#list>
void ${svc.id()}_doSet(PropertyOperation *o, Product *product)
{
    switch (o->pid.iid)
    {
<#list svc.properties as p>
<#if p.property.writable()>
        case ${p.iidMacro()}:
            ${p.id()}_doSet(o, product);
            break;

</#if>
</#list>
        default:
            o->status = IOT_STATUS_PROPERTY_NOT_FOUND;
            break;
    }
}
