#ifndef __${productId?upper_case}_H__
#define __${productId?upper_case}_H__

#include <tinyspec/iot_typedef/product/product.h>

TINY_BEGIN_DECLS

Product * ${productId}(const char *serialNumber);

TINY_END_DECLS

#endif /* __${productId?upper_case}_H__ */
