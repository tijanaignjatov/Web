package rs.raf.vebdomaci6;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.glassfish.hk2.utilities.binding.AbstractBinder;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.server.ServerProperties;
import org.glassfish.jersey.server.filter.RolesAllowedDynamicFeature;

import rs.raf.vebdomaci6.filters.AuthFilter;
import rs.raf.vebdomaci6.filters.CorsFilter;
import rs.raf.vebdomaci6.repositories.category.CategoryRepository;
import rs.raf.vebdomaci6.repositories.category.MySqlCategoryRepository;
import rs.raf.vebdomaci6.repositories.comment.CommentRepository;
import rs.raf.vebdomaci6.repositories.comment.MySqlCommentRepository;

import rs.raf.vebdomaci6.repositories.comment.CommentReactionRepository;
import rs.raf.vebdomaci6.repositories.comment.MySqlCommentReactionRepository;

import rs.raf.vebdomaci6.repositories.event.*;

import rs.raf.vebdomaci6.repositories.rsvp.MySqlRsvpRepository;
import rs.raf.vebdomaci6.repositories.rsvp.RsvpRepository;
import rs.raf.vebdomaci6.repositories.tag.MySqlTagRepository;
import rs.raf.vebdomaci6.repositories.tag.TagRepository;
import rs.raf.vebdomaci6.repositories.user.MySqlUserRepository;
import rs.raf.vebdomaci6.repositories.user.UserRepository;
import rs.raf.vebdomaci6.services.*;

import javax.inject.Singleton;
import javax.ws.rs.ApplicationPath;
import javax.ws.rs.ext.ContextResolver;


@ApplicationPath("/api")
public class HelloApplication extends ResourceConfig {

    public HelloApplication() {
        property(ServerProperties.BV_SEND_ERROR_IN_RESPONSE, true);
        property(ServerProperties.TRACING, "OFF");

        register(AuthFilter.class);
        register(RolesAllowedDynamicFeature.class);
        register(JacksonFeature.class);

        register(new ContextResolver<ObjectMapper>() {
            private final ObjectMapper mapper = new ObjectMapper()
                    .registerModule(new JavaTimeModule())
                    .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

            @Override
            public ObjectMapper getContext(Class<?> type) {
                return mapper;
            }
        });

        register(CorsFilter.class);


        register(new AbstractBinder() {
            @Override protected void configure() {
                //repo
                bind(MySqlUserRepository.class).to(UserRepository.class).in(Singleton.class);
                bind(MySqlEventRepository.class).to(EventRepository.class).in(Singleton.class);
                bind(MySqlEventReactionRepository.class).to(EventReactionRepository.class).in(Singleton.class);
                bind(MySqlCommentReactionRepository.class).to(CommentReactionRepository.class).in(Singleton.class);
                bind(MySqlCategoryRepository.class).to(CategoryRepository.class).in(Singleton.class);
                bind(MySqlTagRepository.class).to(TagRepository.class).in(Singleton.class);
                bind(MySqlCommentRepository.class).to(CommentRepository.class).in(Singleton.class);
                bind(MySqlRsvpRepository.class).to(RsvpRepository.class).in(Singleton.class);
                bind(MySqlEventViewRepository.class).to(EventViewRepository.class).in(Singleton.class);

                //service
                bind(AuthService.class).to(AuthService.class).in(Singleton.class);
                bind(UserService.class).to(UserService.class).in(Singleton.class);
                bind(EventService.class).to(EventService.class).in(Singleton.class);
                bind(CategoryService.class).to(CategoryService.class).in(Singleton.class);
                bind(TagService.class).to(TagService.class).in(Singleton.class);
                bind(CommentService.class).to(CommentService.class).in(Singleton.class);
                bind(RsvpService.class).to(RsvpService.class).in(Singleton.class);
                bind(ReactionService.class).to(ReactionService.class).in(Singleton.class);
                bind(ViewService.class).to(ViewService.class).in(Singleton.class);
            }

        });


        packages("rs.raf.vebdomaci6");
    }
}
