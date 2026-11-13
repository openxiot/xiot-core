#ifndef __OnActionInvoke_H__
#define __OnActionInvoke_H__

#include <tinyspec/iot_typedef/operation/action_operation.h>
#include <tinyspec/iot_typedef/product/product.h>

TINY_BEGIN_DECLS

void OnActionInvoke(ActionOperation *o, void *product);

TINY_END_DECLS

#endif /* __OnActionInvoke_H__ */
