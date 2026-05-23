package com.micros.inventory.productos;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Map;

public interface productoService {

    List<productos> findAll();

    productos findById(Long id);

    productos save(productos producto);

    productos update(Long id, productos producto);

    productos partialUpdate(Long id, Map<String, Object> fields);

    void delete(Long id);

    Page<productos> findPaginated(Pageable pageable);

    productos reservarStock(Long productoId, Integer cantidad);
}
