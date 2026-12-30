package com.fabbid.procurement.common.persistence;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface DbRules {
  String[] value();
}
