#include "${svc.id()}_doSet.h"
#include "product/iid/IID.h"
#include <tinyspec/typedef/product/product.h>
#include <tinyspec/typedef/status/iot_status.h>

<#list svc.properties as p>
<#if p.property.writable()>
#include "properties/${p.id()}_doSet.h"
</#if>
</#list>
<#assign hasSet = false>
<#list svc.properties as p>
<#if p.property.writable()><#assign hasSet = true></#if>
</#list>

void ${svc.id()}_doSet(PropertyOperation *o, Product *product)
{
<#if !hasSet>
    (void) product;

</#if>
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
