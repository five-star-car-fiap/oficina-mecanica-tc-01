package br.com.xpto.user.presentation;

import br.com.xpto.user.exception.InvalidUserIdException;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class UserIdRequestConverter implements Converter<String, UserIdRequest> {

    @Override
    public UserIdRequest convert(String source) {
        long id;
        try {
            id = Long.parseLong(source);
        } catch (NumberFormatException ex) {
            throw new InvalidUserIdException("User ID must be a valid integer.");
        }
        return new UserIdRequest(id);
    }
}