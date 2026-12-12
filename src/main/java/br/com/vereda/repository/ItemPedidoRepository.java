package br.com.vereda.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.vereda.ItemPedidoId;
import br.com.vereda.Item_pedido;

public interface ItemPedidoRepository extends JpaRepository<Item_pedido, ItemPedidoId> {

    boolean existsByPedido_Usuario_IdAndLivro_Id(Long usuarioId, Long livroId);

}
