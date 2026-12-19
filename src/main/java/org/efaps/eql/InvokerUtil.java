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

import java.util.ArrayList;
import java.util.List;

import org.efaps.eql.stmt.impl.NonOpPrint;
import org.efaps.eql.stmt.parts.where.AbstractWhere;
import org.efaps.util.EFapsException;

/**
 * TODO comment!
 *
 * @author The eFaps Team
 */
public final class InvokerUtil
{

    /**
     * Singelton.
     */
    private InvokerUtil()
    {
    }

    /**
     * Gets the.
     *
     * @param _where the where
     * @return the i query part
     * @throws EFapsException on error
     */
    public static List<AbstractWhere> analyzeWheres(final String _where)
        throws EFapsException
    {
        final List<AbstractWhere> ret = new ArrayList<>();
        try {
            final NonOpPrint print = (NonOpPrint) new EQLInvoker().invoke("print query type EFaps_ATypeName where "
                            + _where + " select attribute[OID]");
            if (print != null) {
                ret.addAll(print.getWheres());
            }
        } catch (final Exception e) {
            throw new EFapsException(InvokerUtil.class.getName(), e);
        }
        return ret;
    }
}
