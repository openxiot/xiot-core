#ifndef __${pv.id()}_doSet_H__
#define __${pv.id()}_doSet_H__

#include <tinyspec/iot_typedef/operation/property_operation.h>
#include <tinyspec/iot_typedef/product/product.h>

TINY_BEGIN_DECLS

void ${pv.id()}_doSet(PropertyOperation *o, Product *product);

TINY_END_DECLS

#endif /* __${pv.id()}_doSet_H__ */
