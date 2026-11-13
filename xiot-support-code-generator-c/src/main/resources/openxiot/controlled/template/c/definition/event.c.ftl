#include "${ev.id()}.h"
#include "iid/IID.h"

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

    } while (false);

    return thiz;
}
