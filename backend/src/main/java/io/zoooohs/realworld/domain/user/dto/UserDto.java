package io.zoooohs.realworld.domain.user.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

public class UserDto {

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Registration {
        @JsonProperty("user")
        private Registration.User user;

        @Getter
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class User {
            @NotBlank(message = "can't be blank")
            private String username;
            @NotBlank(message = "can't be blank")
            @Email(message = "is invalid")
            private String email;
            @NotBlank(message = "can't be blank")
            private String password;
        }
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Login {
        @JsonProperty("user")
        private Login.User user;

        @Getter
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class User {
            @NotBlank(message = "can't be blank")
            @Email(message = "is invalid")
            private String email;
            @NotBlank(message = "can't be blank")
            private String password;
        }
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Update {
        @JsonProperty("user")
        private Update.User user;

        @Getter
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class User {
            private String email;
            private String password;
            private String username;
            private String bio;
            private String image;
        }
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        @JsonProperty("user")
        private Response.User user;

        @Getter
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class User {
            private String email;
            private String token;
            private String username;
            private String bio;
            private String image;
        }
    }
}
