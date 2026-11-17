#include "action_results.h"
#include <tinycore/tiny_alloc.h>

<#list services as s>
<#list s.actions as a>
<#if a.hasOut()>
${a.implResultId()} * ${a.implResultId()}_New(void)
{
    return (${a.implResultId()} *)tiny_calloc(1, sizeof(${a.implResultId()}));
}

void ${a.implResultId()}_Delete(${a.implResultId()} *thiz)
{
    if (thiz == NULL)
    {
        return;
    }
<#list a.outArgProps() as pv>
<#if pv.isResultString()>
    tiny_free(thiz->${pv.resultMemberName()});
</#if>
</#list>
    tiny_free(thiz);
}

</#if>
</#list>
</#list>