#include "${svc.id()}_doInvoke.h"
#include "product/iid/IID.h"
#include <tinyspec/iot_typedef/product/product.h>
#include <tinyspec/iot_typedef/status/iot_status.h>

<#list svc.actions as a>
#include "actions/${a.id()}_doInvoke.h"
</#list>

void ${svc.id()}_doInvoke(ActionOperation *o, Product *product)
{
    switch (o->aid.iid)
    {
<#list svc.actions as a>
        case ${a.iidMacro()}:
            ${a.id()}_doInvoke(o, product);
            break;

</#list>
        default:
            o->status = IOT_STATUS_ACTION_NOT_FOUND;
            break;
    }
}
