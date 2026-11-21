#include "${ev.id()}.h"
#include "product/iid/IID.h"

Event * ${ev.id()}(void)
{
    Event *thiz = NULL;

    do
    {
        thiz = Event_NewInstance(${ev.iidMacro()}, "${svc.ns()}", "${ev.event.type().name()}", ${ev.typeCode()}, NULL);
        if (thiz == NULL)
        {
            break;
        }

<#list ev.args() as arg>
        if (RET_FAILED(Event_ArgumentAddEx(thiz, ${arg.iidMacro()}, ${arg.minRepeat()}, ${arg.maxRepeat()})))
        {
            Event_Delete(thiz);
            thiz = NULL;
            break;
        }

</#list>
    } while (false);

    return thiz;
}
