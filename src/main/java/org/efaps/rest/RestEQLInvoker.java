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
package org.efaps.rest;

import java.util.UUID;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.efaps.db.Insert;
import org.efaps.db.stmt.DeleteStmt;
import org.efaps.db.stmt.InsertStmt;
import org.efaps.db.stmt.PrintStmt;
import org.efaps.db.stmt.UpdateStmt;
import org.efaps.eql.EQL;
import org.efaps.json.reply.ErrorReply;
import org.efaps.util.EFapsException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * TODO comment!
 *
 * @author The eFaps Team
 */
@Path("/eql")
public class RestEQLInvoker
    extends AbstractRest
{

    /**
     * Logging instance used in this class.
     */
    private static final Logger LOG = LoggerFactory.getLogger(RestEQLInvoker.class);

    /**
     * Prints the.
     *
     * @param _origin the origin
     * @param _stmt the stmt
     * @return not implemented.
     */
    @Path("print")
    @GET
    @Produces({ MediaType.APPLICATION_JSON, MediaType.TEXT_PLAIN })
    public Response print(@QueryParam("origin") final String origin,
                          @QueryParam("stmt") final String stmt)
    {
        Response ret = null;
        if (StringUtils.isEmpty(origin) || StringUtils.isEmpty(stmt)) {
            final ErrorReply reply = new ErrorReply()
                            .setError("Missing query parameter")
                            .setMessage("query parameters origin and stmt are required");
            ret = Response.status(Response.Status.PRECONDITION_FAILED).type(MediaType.APPLICATION_JSON)
                            .entity(getJSONReply(reply)).build();
        } else {
            try {
                registerEQLStmt(origin, stmt);
                final var eqlStmt = EQL.getStatement(stmt);
                if (eqlStmt instanceof final PrintStmt printStmt) {
                    final var values = printStmt.evaluate().getData();
                    final var datalist = getJSONReply(values);
                    ret = Response.ok().type(MediaType.APPLICATION_JSON).entity(getJSONReply(datalist)).build();
                } else {
                    LOG.warn("Only print on print endpoint");
                }
            } catch (final Exception e) {
                LOG.error("Error processing data.", e);
                final ErrorReply reply = new ErrorReply()
                                .setError(e.getClass().getName())
                                .setMessage(e.getMessage())
                                .setStacktrace(ExceptionUtils.getStackTrace(e));
                ret = Response.serverError().type(MediaType.APPLICATION_JSON).entity(getJSONReply(reply)).build();
            }
        }
        return ret;
    }

    /**
     * Update.
     *
     * @param _origin the origin
     * @param _stmt the stmt
     * @return not implemented.
     */
    @Path("update")
    @GET
    @Produces({ MediaType.APPLICATION_JSON, MediaType.TEXT_PLAIN })
    public Response update(@QueryParam("origin") final String origin,
                           @QueryParam("stmt") final String stmt)
    {
        Response ret = null;
        if (StringUtils.isEmpty(origin) || StringUtils.isEmpty(stmt)) {
            final ErrorReply reply = new ErrorReply()
                            .setError("Missing query parameter")
                            .setMessage("query parameters origin and stmt are required");
            ret = Response.status(Response.Status.PRECONDITION_FAILED).type(MediaType.APPLICATION_JSON)
                            .entity(getJSONReply(reply)).build();
        } else {
            // only permit updates on this url
            try {
                registerEQLStmt(origin, stmt);
                final var eqlStmt = EQL.getStatement(stmt);
                if (eqlStmt instanceof final UpdateStmt updateStmt) {
                    updateStmt.execute();
                    ret = Response.ok().type(MediaType.APPLICATION_JSON).build();
                } else {
                    LOG.warn("Only update on update endpoint");
                }
            } catch (final Exception e) {
                LOG.error("Error processing data.", e);
                final ErrorReply reply = new ErrorReply()
                                .setError(e.getClass().getName())
                                .setMessage(e.getMessage())
                                .setStacktrace(ExceptionUtils.getStackTrace(e));
                ret = Response.serverError().type(MediaType.APPLICATION_JSON).entity(getJSONReply(reply)).build();
            }
        }
        return ret;
    }

    /**
     * Insert.
     *
     * @param _origin the origin
     * @param _stmt the stmt
     * @return not implemented.
     */
    @Path("insert")
    @GET
    @Produces({ MediaType.APPLICATION_JSON, MediaType.TEXT_PLAIN })
    public Response insert(@QueryParam("origin") final String origin,
                           @QueryParam("stmt") final String stmt)
    {
        Response ret = null;
        if (StringUtils.isEmpty(origin) || StringUtils.isEmpty(stmt)) {
            final ErrorReply reply = new ErrorReply()
                            .setError("Missing query parameter")
                            .setMessage("query parameters origin and stmt are required");
            ret = Response.status(Response.Status.PRECONDITION_FAILED).type(MediaType.APPLICATION_JSON)
                            .entity(getJSONReply(reply)).build();
        } else {

            try {
                registerEQLStmt(origin, stmt);
                final var eqlStmt = EQL.getStatement(stmt);
                if (eqlStmt instanceof final InsertStmt insertStmt) {
                    final var instance = insertStmt.execute();
                    ret = Response.ok().type(MediaType.APPLICATION_JSON).entity(instance.getOid()).build();
                } else {
                    LOG.warn("Only insert on insert endpoint");
                }
            } catch (final Exception e) {
                LOG.error("Error processing data.", e);
                final ErrorReply reply = new ErrorReply()
                                .setError(e.getClass().getName())
                                .setMessage(e.getMessage())
                                .setStacktrace(ExceptionUtils.getStackTrace(e));
                ret = Response.serverError().type(MediaType.APPLICATION_JSON).entity(getJSONReply(reply)).build();
            }
        }
        return ret;
    }

    /**
     * Delete.
     *
     * @param _origin the origin
     * @param _stmt the stmt
     * @return not implemented.
     */
    @Path("delete")
    @GET
    @Produces({ MediaType.APPLICATION_JSON, MediaType.TEXT_PLAIN })
    public Response delete(@QueryParam("origin") final String origin,
                           @QueryParam("stmt") final String stmt)
    {
        Response ret = null;
        if (StringUtils.isEmpty(origin) || StringUtils.isEmpty(stmt)) {
            final ErrorReply reply = new ErrorReply()
                            .setError("Missing query parameter")
                            .setMessage("query parameters origin and stmt are required");
            ret = Response.status(Response.Status.PRECONDITION_FAILED).type(MediaType.APPLICATION_JSON)
                            .entity(getJSONReply(reply)).build();
        } else {
            try {
                registerEQLStmt(origin, stmt);
                final var eqlStmt = EQL.getStatement(stmt);
                if (eqlStmt instanceof final DeleteStmt deleteStmt) {
                    deleteStmt.execute();
                    ret = Response.ok().type(MediaType.APPLICATION_JSON).build();
                } else {
                    LOG.warn("Only insert on insert endpoint");
                }
            } catch (final Exception e) {
                LOG.error("Error processing data.", e);
                final ErrorReply reply = new ErrorReply()
                                .setError(e.getClass().getName())
                                .setMessage(e.getMessage())
                                .setStacktrace(ExceptionUtils.getStackTrace(e));
                ret = Response.serverError().type(MediaType.APPLICATION_JSON).entity(getJSONReply(reply)).build();
            }
        }
        return ret;
    }

    /**
     * Register eql stmt.
     *
     * @param _origin the origin
     * @param _stmt the stmt
     * @throws EFapsException on error
     */
    protected void registerEQLStmt(final String _origin,
                                   final String _stmt)
        throws EFapsException
    {
        // Common_HistoryEQL
        final Insert insert = new Insert(UUID.fromString("c96c63b5-2d4c-4bf9-9627-f335fd9c7a84"));
        insert.add("Origin", "REST: " + (_origin == null ? "" : _origin));
        insert.add("EQLStatement", _stmt);
        insert.execute();
    }
}
