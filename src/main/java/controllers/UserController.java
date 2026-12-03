package controllers;

import java.util.List;

import dtos.LoginRequestDTO;
import dtos.LoginResponseDTO;
import dtos.RegisterRequestDTO;
import dtos.UserResponseDTO;
import dtos.UserUpdateDTO;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import services.UserService;

@ApplicationScoped
@Path("/user")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class UserController {

    @Inject
    UserService us;

    @POST
    @Path("/register")
    public UserResponseDTO create(@Valid RegisterRequestDTO req) {
        return us.create(req);
    }

    @POST
    @Path("/login")
    public LoginResponseDTO login(@Valid LoginRequestDTO req) {
        return us.login(req);
    }

    @PUT
    @Path("/update/{id}")
    public UserUpdateDTO update(@PathParam("id") Long id, @Valid UserUpdateDTO req) {
        return us.update(id, req);
    }

    @GET 
    @RolesAllowed("ADM") 
    @Path("/list")
    public List<UserResponseDTO> listAll(){
        return us.findAll();
    }

    @GET
    @Path("/{id}")
    public UserResponseDTO listById(@PathParam("id") Long id){
        return us.userById(id);
    }

    @GET
    @Path("/verify")
    @PermitAll
    public Response verifyEmail(@QueryParam("token") String token) {
        us.verifyEmail(token);
        return Response.ok("{\"message\": \"E-mail confirmado com sucesso!\"}").build();
    }
}