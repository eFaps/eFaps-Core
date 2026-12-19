/*
 * Copyright © 2003 - 2024 The eFaps Team (-)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.efaps.eql;

import java.util.UUID;

import org.efaps.admin.datamodel.Attribute;
import org.efaps.admin.datamodel.Type;
import org.efaps.api.ci.DMAttributeType;
import org.efaps.db.stmt.CIPrintStmt;
import org.efaps.eql2.ICIPrintTypeStatement;
import org.efaps.json.ci.AbstractCI;
import org.efaps.json.ci.AttributeType;
import org.efaps.util.UUIDUtil;
import org.efaps.util.cache.CacheReloadException;

/**
 * The Class JSONCI.
 *
 * @author The eFaps Team
 */
public final class JSONCI
{

    /**
     * Singelton.
     */
    private JSONCI()
    {
    }

    public static AbstractCI<?> getCI(final CIPrintStmt _stmt)
        throws CacheReloadException
    {
        final var eqlStmt = _stmt.getStmt();
        AbstractCI<?> ret = null;
        if (eqlStmt instanceof ICIPrintTypeStatement) {

            final var typeName = ((ICIPrintTypeStatement) eqlStmt).getTypeName();

            final Type type;
            if (UUIDUtil.isUUID(typeName)) {
                type = Type.get(UUID.fromString(typeName));
            } else {
                type = Type.get(typeName);
            }
            if (type != null) {
                final org.efaps.json.ci.Type jsonType = new org.efaps.json.ci.Type().setName(type.getName())
                                .setUUID(type.getUUID())
                                .setId(type.getId());
                for (final Attribute attr : type.getAttributes().values()) {
                    final AttributeType attrType = new AttributeType().setName(attr.getAttributeType().getName());
                    switch (DMAttributeType.fromValue(attr.getAttributeType().getName())) {
                        case LINK:
                        case LINK_WITH_RANGES:
                        case STATUS:
                            if (attr.hasLink()) {
                                attrType.setInfo(attr.getLink().getName() + ", " + attr.getLink().getUUID());
                            }
                            break;
                        default:
                            break;
                    }
                    jsonType.addAttribute(new org.efaps.json.ci.Attribute().setName(attr.getName()).setType(attrType));
                }
                ret = jsonType;
            }

        }
        return ret;
    }
}
