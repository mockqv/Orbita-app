package orbita.api.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import orbita.api.dto.Dto.CategoriaDTO;
import orbita.api.dto.Dto.ViagemDTO;
import orbita.dao.CategoriaDAO;
import orbita.dao.ViagemDAO;

/** Catálogo: categorias e viagens (com a ficha do corpo celeste). */
@RestController
@RequestMapping("/api")
public class ViagemController {

    private final ViagemDAO viagemDAO = new ViagemDAO();
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();

    @GetMapping("/categorias")
    public List<CategoriaDTO> categorias() {
        return categoriaDAO.listar().stream().map(CategoriaDTO::de).toList();
    }

    @GetMapping("/viagens")
    public List<ViagemDTO> viagens(@RequestParam(required = false) Integer categoria) {
        var lista = (categoria == null) ? viagemDAO.listar() : viagemDAO.listarPorCategoria(categoria);
        return lista.stream().map(ViagemDTO::de).toList();
    }

    @GetMapping("/viagens/{id}")
    public ResponseEntity<ViagemDTO> detalhe(@PathVariable int id) {
        return viagemDAO.buscarPorId(id)
                .map(v -> ResponseEntity.ok(ViagemDTO.de(v)))
                .orElse(ResponseEntity.notFound().build());
    }
}
