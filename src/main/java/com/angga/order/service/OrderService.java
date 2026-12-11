package com.angga.order.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.angga.order.dto.OrderEvent;
import com.angga.order.entity.Order;
import com.angga.order.messaging.OrderEventPublisher;
import com.angga.order.repository.OrderRepository;
import com.angga.order.security.ServiceTokenProvider;
import com.angga.order.vo.Pelanggan;
import com.angga.order.vo.Produk;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class OrderService {
  @Autowired
  private OrderRepository orderRepository;

  @Autowired
  private DiscoveryClient discoveryClient;

  @Autowired
  private OrderEventPublisher orderEventPublisher;

  @Autowired
  private ServiceTokenProvider serviceTokenProvider;

  private RestTemplate restTemplate = new RestTemplate();

  public Order saveOrder(Order order) {
    log.info("Menyimpan order: {}", order);
    Order saved = orderRepository.save(order);
    orderEventPublisher.publishOrderCreated(buildOrderEvent(saved));
    log.info("Order berhasil disimpan dengan ID: {}", saved.getId());
    return saved;
  }

  public void deleteOrder(Long id) {
    log.info("Menghapus order dengan ID: {}", id);
    Order existing = orderRepository.findById(id).orElse(null);
    if (existing != null) {
      orderRepository.deleteById(id);
      orderEventPublisher.publishOrderDeleted(buildOrderEvent(existing));
      log.info("Order dengan ID {} berhasil dihapus", id);
    } else {
      log.warn("Order dengan ID {} tidak ditemukan", id);
    }
  }

  public Order updateOrder(Long id, Order order) {
    log.info("Memperbarui order dengan ID: {}, data: {}", id, order);
    Order existingOrder = orderRepository.findById(id).orElse(null);
    if (existingOrder != null) {
      existingOrder.setProduk_id(order.getProduk_id());
      existingOrder.setPelanggan_id(order.getPelanggan_id());
      existingOrder.setTgl_trans(order.getTgl_trans());
      existingOrder.setJumlah(order.getJumlah());
      existingOrder.setTotal(order.getTotal());
      Order updated = orderRepository.save(existingOrder);
      orderEventPublisher.publishOrderUpdated(buildOrderEvent(updated));
      log.info("Order dengan ID {} berhasil diperbarui", id);
      return updated;
    }
    log.warn("Order dengan ID {} tidak ditemukan", id);
    return null;
  }

  private OrderEvent buildOrderEvent(Order order) {
    OrderEvent event = new OrderEvent();
    event.setId(order.getId());
    event.setProdukId(order.getProduk_id());
    event.setPelangganId(order.getPelanggan_id());
    event.setTglTrans(order.getTgl_trans());
    event.setJumlah(order.getJumlah());
    event.setTotal(order.getTotal());

    try {
      Produk produk = fetchProduk(order.getProduk_id());
      if (produk != null) {
        event.setProdukNama(produk.getNama());
        event.setProdukHarga(produk.getHarga());
      }
      Pelanggan pelanggan = fetchPelanggan(order.getPelanggan_id());
      if (pelanggan != null) {
        event.setPelangganNama(pelanggan.getNama());
        event.setPelangganAlamat(pelanggan.getAlamat());
        event.setEmail(pelanggan.getEmail());
      }
    } catch (Exception e) {
      log.error("Gagal mengambil detail produk/pelanggan: {}", e.getMessage());
    }

    return event;
  }

  private Produk fetchProduk(Long produkId) {
    ServiceInstance instance = discoveryClient.getInstances("PRODUK").get(0);
    return restTemplate.exchange(
        instance.getUri() + "/api/produk/" + produkId,
        HttpMethod.GET,
        new HttpEntity<>(serviceHeaders()),
        Produk.class).getBody();
  }

  public Long Tambah(Long x1, Long x2, Long x3) {
    return x1 + x2 + x3;
  }

  private Pelanggan fetchPelanggan(Long pelangganId) {
    ServiceInstance instance = discoveryClient.getInstances("PELANGGAN").get(0);
    return restTemplate.exchange(
        instance.getUri() + "/api/pelanggan/" + pelangganId,
        HttpMethod.GET,
        new HttpEntity<>(serviceHeaders()),
        Pelanggan.class).getBody();
  }

  /**
   * Header token internal, karena service produk & pelanggan hanya boleh diakses
   * admin.
   */
  private HttpHeaders serviceHeaders() {
    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(serviceTokenProvider.token());
    return headers;
  }

}
