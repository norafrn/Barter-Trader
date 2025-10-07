package com.example.group7_bartertrade;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import com.example.group7_bartertrade.core.Offer;
import com.example.group7_bartertrade.core.Product;

public class OfferUnitTest {
  private Product receiverProduct;
  private Product providerProduct;
  private Offer offer;

  @Before
  public void setUp() {
    // Create test products
    receiverProduct = new Product("TestItem1", "Category1", "New", "Description1", "ID1");
    providerProduct = new Product("TestItem2", "Category2", "Used", "Description2", "ID2");
    // Create test offer
    offer = new Offer(receiverProduct, providerProduct, "ID");
  }

  @Test
  public void testInitialStatus() {
    assertEquals("Initial status should be Pending", "Pending", offer.getStatus());
  }

  @Test
  public void testAcceptOffer() {
    offer.accept();
    assertEquals("Status should be Accepted after accepting", "Accepted", offer.getStatus());
  }

  @Test
  public void testDeclineOffer() {
    offer.decline();
    assertEquals("Status should be Declined after declining", "Declined", offer.getStatus());
  }

  @Test
  public void testGetReceiverProduct() {
    assertEquals("Should return correct receiver product", receiverProduct, offer.getReceiverProduct());
  }

  @Test
  public void testGetProviderProduct() {
    assertEquals("Should return correct provider product", providerProduct, offer.getProviderProduct());
  }

  @Test
  public void testSetReceiverProduct() {
    Product newProduct = new Product("NewItem", "NewCategory", "New", "NewDescription", "NewID");
    offer.setReceiverProduct(newProduct);
    assertEquals("Should update receiver product", newProduct, offer.getReceiverProduct());
  }

  @Test
  public void testSetProviderProduct() {
    Product newProduct = new Product("NewItem", "NewCategory", "New", "NewDescription", "NewID");
    offer.setProviderProduct(newProduct);
    assertEquals("Should update provider product", newProduct, offer.getProviderProduct());
  }
}