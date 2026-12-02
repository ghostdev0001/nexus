package li.nexus.nexus.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ItemPostDTO {
    @NotNull(message = "O ID do material não pode ser vazio")
    private Long materialId;
    @Positive(message = "A quantidade de itens deve ser maior que zero")
    private Integer quantidade;
}
