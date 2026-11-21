#ifndef __EVENT_OCCURRED_H__
#define __EVENT_OCCURRED_H__

#include <tinycore/tiny_typedef.h>
#include <tinyspec/typedef/product/product.h>
<#if hasCombinations>
#include "combination_values.h"
</#if>

TINY_BEGIN_DECLS

<#list services as s>
<#list s.events as e>

// 事件：${s.comment()}.${e.comment()}
TinyRet ${e.notifyId()}(
    Product *product<#list e.args() as a>,
    ${a.decl()}</#list>
);
</#list>
</#list>

TINY_END_DECLS

#endif /* __EVENT_OCCURRED_H__ */
