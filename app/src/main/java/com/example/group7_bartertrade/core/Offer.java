package com.example.group7_bartertrade.core;


public class Offer {
  /**
   * receiverProduct = product of the reciever that he is offering to the provider;
   * providerProduct = product of the provider that the reciever wants;
   * status = status of the produact whether pending, accepted or declined;
   *
   */

  private Product receiverProduct;
  private Product providerProduct;
  private String status;
  private final String id;

  /*
  Sets the receiverProduct, providerProduct, status.
  */
  public Offer(Product receiverProduct, Product providerProduct, String id) {
    this.receiverProduct = receiverProduct;
    this.providerProduct = providerProduct;
    this.status = "Pending";
    this.id = id;
  }

  // Getters and setters
  public Product getReceiverProduct() {
    return receiverProduct;
  }

  public void setReceiverProduct(Product receiverProduct) {
    this.receiverProduct = receiverProduct;
  }

  public Product getProviderProduct() {
    return providerProduct;
  }

  public void setProviderProduct(Product providerProduct) {
    this.providerProduct = providerProduct;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public String getID() {
    return this.id;
  }

  public void accept() {
    this.status = "Accepted";
  }

  public void decline() {
    this.status = "Declined";
  }

}
