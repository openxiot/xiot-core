#include <tinycore/tiny_log.h>
#include <tinyspec/iot_typedef/product/product.h>
#include <tinyspec/iot_typedef/product/handler/property_handler.h>
#include <tinyspec/iot_typedef/status/iot_status.h>
#include "${svc.id()}_doGet.h"
#include "iid/IID.h"

<#list svc.properties as p>
<#if p.property.readable()>
static void ${p.id()}_doGet(PropertyOperation *o, Product *product)
{
    o->status = IOT_STATUS_COMPLETED;
    PropertyHandler_NotifyGet(o, product);
}

</#if>
</#list>
void ${svc.id()}_doGet(PropertyOperation *o, Product *product)
{
    switch (o->pid.iid)
    {
<#list svc.properties as p>
<#if p.property.readable()>
        case ${p.iidMacro()}:
            ${p.id()}_doGet(o, product);
            break;

</#if>
</#list>
        default:
            o->status = IOT_STATUS_PROPERTY_NOT_FOUND;
            break;
    }
}
