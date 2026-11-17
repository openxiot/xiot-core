#ifndef __PRODUCT_IMPL_H__
#define __PRODUCT_IMPL_H__

#include <tinycore/tiny_typedef.h>
#include "action_results.h"

TINY_BEGIN_DECLS

<#list services as s>
<#list s.properties as p>
<#if !p.combination() && (p.property.readable() || p.combinationMember)>
// 读：${s.comment()}.${p.comment()}
${p.implType()} ${p.implGetterId()}(void);
</#if>
<#if !p.combination() && (p.property.writable() || p.combinationMember)>
// 写：${s.comment()}.${p.comment()}
void ${p.implSetterId()}(${p.implType()} value);
</#if>
</#list>
<#list s.actions as a>
// 动作：${s.comment()}.${a.comment()}
<#if a.hasOut()>const ${a.implResultId()} * ${a.implInvokeId()}(${a.invokeArgsDecl()});
<#else>void ${a.implInvokeId()}(${a.invokeArgsDecl()});
</#if>
</#list>
</#list>

TINY_END_DECLS

#endif /* __PRODUCT_IMPL_H__ */
