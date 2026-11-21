#include "${svc.id()}.h"
<#list svc.properties as p>
#include "${definitionFolder}/${svc.id()}/properties/${p.id()}.h"
</#list>
<#list svc.actions as a>
#include "${definitionFolder}/${svc.id()}/actions/${a.id()}.h"
</#list>
<#list svc.events as e>
#include "${definitionFolder}/${svc.id()}/events/${e.id()}.h"
</#list>
#include "product/iid/IID.h"

Service * ${svc.id()}(void)
{
    Service *thiz = NULL;

    do
    {
        thiz = Service_NewInstance(${svc.iidMacro()}, "${svc.ns()}", "${svc.service.type().name()}", ${svc.typeCode()}, NULL);
        if (thiz == NULL)
        {
            break;
        }

<#list svc.properties as p>
        Property *prop_${p.iid()} = ${p.id()}();
        if (prop_${p.iid()} == NULL)
        {
            Service_Delete(thiz);
            thiz = NULL;
            break;
        }

        if (RET_FAILED(TinyList_AddTail(&thiz->properties, prop_${p.iid()})))
        {
            Service_Delete(thiz);
            thiz = NULL;
            break;
        }

</#list>
<#list svc.actions as a>
        Action *act_${a.iid()} = ${a.id()}();
        if (act_${a.iid()} == NULL)
        {
            Service_Delete(thiz);
            thiz = NULL;
            break;
        }

        if (RET_FAILED(TinyList_AddTail(&thiz->actions, act_${a.iid()})))
        {
            Service_Delete(thiz);
            thiz = NULL;
            break;
        }

</#list>
<#list svc.events as e>
        Event *evt_${e.iid()} = ${e.id()}();
        if (evt_${e.iid()} == NULL)
        {
            Service_Delete(thiz);
            thiz = NULL;
            break;
        }

        if (RET_FAILED(TinyList_AddTail(&thiz->events, evt_${e.iid()})))
        {
            Service_Delete(thiz);
            thiz = NULL;
            break;
        }

</#list>
<#list svc.properties as p>
<#if p.combination()>
<#list p.memberViews() as m>
        if (RET_FAILED(Property_MemberAdd(prop_${p.iid()}, prop_${m.iid()})))
        {
            Service_Delete(thiz);
            thiz = NULL;
            break;
        }

</#list>
</#if>
</#list>
    } while (false);

    return thiz;
}
