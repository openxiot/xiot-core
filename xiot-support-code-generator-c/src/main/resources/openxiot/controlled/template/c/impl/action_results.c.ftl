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
<#list a.outArgs() as arg>
<#if arg.pv().combination()>
<#if arg.list()>
    tiny_free(thiz->${arg.name()}.items);
</#if>
<#else>
<#if arg.list()>
<#if arg.pv().isResultString()>
    {
        uint32_t i = 0;

        for (i = 0; i < thiz->${arg.name()}_count; ++i)
        {
            tiny_free(thiz->${arg.name()}[i]);
        }
    }

</#if>
    tiny_free(thiz->${arg.name()});
<#else>
<#if arg.pv().isResultString()>
    tiny_free(thiz->${arg.name()});
</#if>
</#if>
</#if>
</#list>
    tiny_free(thiz);
}

</#if>
</#list>
</#list>
