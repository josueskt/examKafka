package com.micros.inventory.productos;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class productoServiceImplement implements productoService {

    private final productosRepository repository;

    @Override
    public List<productos> findAll() {
        return repository.findAll();
    }

    @Override
    public productos findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado con id: " + id));
    }

    @Override
    public productos save(productos producto) {
        return repository.save(producto);
    }

    @Override
    public productos update(Long id, productos producto) {
        findById(id);
        producto.setId(id);
        return repository.save(producto);
    }

    @Override
    public productos partialUpdate(Long id, Map<String, Object> fields) {
        productos existing = findById(id);
        fields.forEach((key, value) -> {
            Field field = ReflectionUtils.findField(productos.class, key);
            if (field != null) {
                field.setAccessible(true);
                ReflectionUtils.setField(field, existing, value);
            }
        });
        return repository.save(existing);
    }

    @Override
    public void delete(Long id) {
        findById(id);
        repository.deleteById(id);
    }

    @Override
    public Page<productos> findPaginated(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Override
    public productos reservarStock(Long productoId, Integer cantidad) {
        productos producto = findById(productoId);
        if (cantidad == null || cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
        }
        if (producto.getStock() < cantidad) {
            throw new IllegalStateException("Stock insuficiente");
        }
        producto.setStock(producto.getStock() - cantidad);
        return repository.save(producto);
    }
}
