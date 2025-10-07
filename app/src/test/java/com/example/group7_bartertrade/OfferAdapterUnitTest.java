// Unit tests - OfferAdapterTest.java
package com.example.group7_bartertrade;

import android.content.Context;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.*;

import com.example.group7_bartertrade.core.Offer;
import com.example.group7_bartertrade.core.Product;
import com.example.group7_bartertrade.util.OfferAdapter;

import java.util.ArrayList;
import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class OfferAdapterUnitTest {
  @Mock
  private Context mockContext;

  @Mock
  private OfferAdapter adapter;
  private List<Offer> testOffers;

  @Before
  public void setUp() {
    testOffers = new ArrayList<>();
    Product receiver = new Product("ReceiverItem", "Category1", "New", "Description1", "ID1");
    Product provider = new Product("ProviderItem", "Category2", "Used", "Description2", "ID2");

    // Add a pending offer
    String offerID = "123";
    testOffers.add(new Offer(receiver, provider, offerID));

    // Add an accepted offer
    Offer acceptedOffer = new Offer(receiver, provider, offerID);
    acceptedOffer.accept();
    testOffers.add(acceptedOffer);

    adapter = new OfferAdapter(mockContext, testOffers);
  }

  @Test
  public void testGetItemCount() {
    assertEquals("Should return correct number of items", 2, adapter.getItemCount());
  }

  @Test
  public void testOffersListModification() {
    int initialSize = adapter.getItemCount();
    testOffers.add(new Offer(new Product("Test", "Test", "Test", "Test", "Test"),
            new Product("Test", "Test", "Test", "Test", "Test"), "TEST_ID"));
    assertEquals("List size should update", initialSize + 1, adapter.getItemCount());
  }
}