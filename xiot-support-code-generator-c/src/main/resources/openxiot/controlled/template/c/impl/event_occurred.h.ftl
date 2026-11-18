#ifndef __EVENT_OCCURRED_H__
#define __EVENT_OCCURRED_H__

#include "tinyspec/typedef/product/product.h"

#include <tinycore/tiny_typedef.h>

TINY_BEGIN_DECLS

<#list services as s>
<#list s.events as e>

// 事件：${s.comment()}.${e.comment()}
void ${e.notifyId()}(
    Product *product<#list e.args() as a>,
    ${a.implType()} ${e.argName(a?index)}</#list>
);
</#list>

</#list>
TINY_END_DECLS

#endif /* __EVENT_OCCURRED_H__ */