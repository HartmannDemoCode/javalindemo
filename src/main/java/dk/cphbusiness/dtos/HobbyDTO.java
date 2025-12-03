package dk.cphbusiness.dtos;

import dk.cphbusiness.persistence.model.Hobby;
import lombok.*;

import java.util.Set;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class HobbyDTO {
    private Long id;
    private String name;
    private String category;
    private Set<String> personEmails;

    public HobbyDTO(Hobby hobby){
        if(hobby.getId() != null)
            this.id = hobby.getId();
        this.name = hobby.getName();
        this.category = hobby.getCategory().name();
        if(hobby.getPersons()!=null)
            this.personEmails = hobby.getPersons().stream().map(person -> person.getEmail()).collect(java.util.stream.Collectors.toSet());
    }

}
