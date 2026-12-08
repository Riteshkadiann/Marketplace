
package edu.team.market.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import com.fasterxml.jackson.annotation.JsonIgnore;

public abstract class Entry {
    @Id public String id;
    @Version @JsonIgnore public Long version;
}
