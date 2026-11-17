#ifndef __ACTION_RESULTS_H__
#define __ACTION_RESULTS_H__

#include <tinycore/tiny_typedef.h>

TINY_BEGIN_DECLS

<#list services as s>
<#list s.actions as a>
<#if a.hasOut()>
/** 动作结果：${s.comment()}.${a.comment()} */
typedef struct
{
<#list a.outArgProps() as pv>
    ${pv.resultType()} ${pv.resultMemberName()};
</#list>
} ${a.implResultId()};

${a.implResultId()} * ${a.implResultId()}_New(void);
void ${a.implResultId()}_Delete(${a.implResultId()} *thiz);

</#if>
</#list>
</#list>
TINY_END_DECLS

#endif /* __ACTION_RESULTS_H__ */