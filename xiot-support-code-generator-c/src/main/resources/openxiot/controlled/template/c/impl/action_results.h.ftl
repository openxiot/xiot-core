#ifndef __ACTION_RESULTS_H__
#define __ACTION_RESULTS_H__

#include <tinycore/tiny_typedef.h>
<#if hasCombinations>
#include "combination_values.h"
</#if>

TINY_BEGIN_DECLS

<#list services as s>
<#list s.actions as a>
<#if a.hasOut()>
/** 动作结果：${s.comment()}.${a.comment()} */
typedef struct
{
<#list a.outArgs() as arg>
<#if arg.pv().combination()>
<#if arg.list()>
    ${arg.pv().listStructName()} ${arg.name()};
<#else>
    ${arg.pv().structName()} ${arg.name()};
</#if>
<#else>
<#if arg.list()>
    ${arg.pv().listPointerType()} ${arg.name()};
    uint32_t ${arg.name()}_count;
<#else>
    ${arg.pv().resultType()} ${arg.name()};
</#if>
</#if>
</#list>
} ${a.implResultId()};

${a.implResultId()} * ${a.implResultId()}_New(void);
void ${a.implResultId()}_Delete(${a.implResultId()} *thiz);

</#if>
</#list>
</#list>
TINY_END_DECLS

#endif /* __ACTION_RESULTS_H__ */
