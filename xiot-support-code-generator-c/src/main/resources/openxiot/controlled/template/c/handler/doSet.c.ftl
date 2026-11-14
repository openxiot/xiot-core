#include "${svc.id()}_doSet.h"
#include "product/iid/IID.h"
#include <tinyspec/iot_typedef/product/product.h>
#include <tinyspec/iot_typedef/status/iot_status.h>

<#list svc.properties as p>
<#if p.property.writable()>
#include "properties/${p.id()}_doSet.h"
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
