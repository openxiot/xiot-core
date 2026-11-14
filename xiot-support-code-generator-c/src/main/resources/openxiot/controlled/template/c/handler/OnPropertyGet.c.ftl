#include <tinycore/tiny_log.h>
#include <tinyspec/iot_typedef/product/product.h>
#include <tinyspec/iot_typedef/status/iot_status.h>
#include "OnPropertyGet.h"
#include "product/iid/IID.h"
<#list services as s>
#include "${s.id()}/${s.id()}_doGet.h"
</#list>

void OnPropertyGet(PropertyOperation *o, void *product)
{
    switch (o->pid.siid)
    {
<#list services as s>
        case ${s.iidMacro()}:
            ${s.id()}_doGet(o, (Product *) product);
            break;

</#list>
        default:
            o->status = IOT_STATUS_SERVICE_NOT_FOUND;
            break;
    }
}
