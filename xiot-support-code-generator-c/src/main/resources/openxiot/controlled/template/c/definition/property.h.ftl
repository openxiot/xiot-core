#ifndef __${pv.id()?upper_case}_H__
#define __${pv.id()?upper_case}_H__

#include <tinyspec/iot_typedef/device/property.h>

TINY_BEGIN_DECLS

Property * ${pv.id()}(void);

TINY_END_DECLS

#endif /* __${pv.id()?upper_case}_H__ */
