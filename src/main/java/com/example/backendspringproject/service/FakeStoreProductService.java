package com.example.backendspringproject.service;

import ch.qos.logback.core.net.SyslogOutputStream;
import com.example.backendspringproject.dto.FakeStoreProductDto;
import com.example.backendspringproject.exceptions.ProductNotFoundException;
import com.example.backendspringproject.models.Product;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

//@AllArgsConstructor
@Service("fakeStoreProductService")
public class FakeStoreProductService implements ProductService {

    private RestTemplate restTemplate;
    private RedisTemplate<String, Object> redisTemplate;

    public FakeStoreProductService(RestTemplate restTemplate, RedisTemplate<String, Object> redisTemplate) {
        this.restTemplate = restTemplate;
        this.redisTemplate = redisTemplate;
    }

    public Product getSingleProduct(Long id) throws ProductNotFoundException {
        Product redisProduct = (Product) redisTemplate.opsForHash().get("Product", "Product_" + id);
        if (redisProduct != null) {
            // Cache Hit
            return redisProduct;
        }
        // Cache miss
        FakeStoreProductDto fakeStoreProductDTO = restTemplate.getForObject(
                "https://fakestoreapi.com/products/" + id,
                FakeStoreProductDto.class
        );

        if (fakeStoreProductDTO == null) {
            throw new ProductNotFoundException("Product not found with id=" + id);
        }

        System.out.println("Object: " + fakeStoreProductDTO);
        redisTemplate.opsForHash().put("Product", "Product_" + id, fakeStoreProductDTO.getProduct());
        return fakeStoreProductDTO.getProduct();
    }



    @Override
    public Page<Product> getAllProducts(Integer pageNum, Integer pageSize, String fieldName, Boolean sortAscending) throws ProductNotFoundException {
        FakeStoreProductDto[] fakeStoreProductDTOs = restTemplate.getForObject(
                "https://fakestoreapi.com/products",
                FakeStoreProductDto[].class
        );

        if (fakeStoreProductDTOs.length == 0) {
            throw new ProductNotFoundException("No products available to list");
        }

        List<Product> products = new ArrayList<>();
        for (FakeStoreProductDto productDTO: fakeStoreProductDTOs) {
            products.add(productDTO.getProduct());
        }

        // Implementing pagination from list of all fetched products
        int start = Math.min(pageNum * pageSize, products.size());
        int end = Math.min((pageNum + 1) * pageSize, products.size());

        List<Product> paginatedProducts = products.subList(start, end);

        try {
            Field field = Product.class.getDeclaredField(fieldName);
            field.setAccessible(true);

            paginatedProducts.sort((p1, p2) -> {
                try {
                    Object val1 = field.get(p1);
                    Object val2 = field.get(p2);

                    if (val1 instanceof Comparable && val2 instanceof Comparable) {
                        if (sortAscending) {
                            return ((Comparable) val1).compareTo(val2);
                        } else {
                            return ((Comparable) val2).compareTo(val1);
                        }
                    } else {
                        throw new IllegalArgumentException("Field " + fieldName + " not comparable");
                    }
                } catch (IllegalAccessException e) {
                    throw new RuntimeException("Error accessing field " + fieldName, e);
                }
            });
        } catch (NoSuchFieldException | RuntimeException e) {
            System.out.println("Ignoring sort on the field " + fieldName + "\n" + e.getMessage());
        }
        return new PageImpl<>(paginatedProducts, PageRequest.of(pageNum, pageSize), products.size());
    }




//    public List<Product> getAllProducts() {
////        FakeStoreProductDto[] fakeStoreProductDtos = restTemplate.getForObject("https://fakestoreapi.com/products",FakeStoreProductDto[].class);
////        List<Product> products = new ArrayList<>();
////        for(FakeStoreProductDto fakeStoreProductDto : fakeStoreProductDtos) {
////            products.add(fakeStoreProductDto.getProduct());
////        }
//        return products;
//
//    }

    @Override
    public Product createProduct(Long id, String title, String description, Double price, String category, String imgUrl) {
        FakeStoreProductDto fakeStoreProductDto = new FakeStoreProductDto();
        fakeStoreProductDto.setId(id);
        fakeStoreProductDto.setTitle(title);
        fakeStoreProductDto.setPrice(price);
        fakeStoreProductDto.setCategory(category);
        fakeStoreProductDto.setDescription(description);
        fakeStoreProductDto.setImage(imgUrl);

        System.out.println("Object: " + fakeStoreProductDto);

        FakeStoreProductDto responce = restTemplate.postForObject("https://fakestoreapi.com/products",
                fakeStoreProductDto, FakeStoreProductDto.class);
        return responce.getProduct();

    }

    public Product updateProduct(Long id, String title, String description, Double price, String category, String imgUrl) throws ProductNotFoundException {
        FakeStoreProductDto fakeStoreProductDto = new FakeStoreProductDto();
        fakeStoreProductDto.setTitle(title);
        fakeStoreProductDto.setPrice(price);
        fakeStoreProductDto.setCategory(category);
        fakeStoreProductDto.setDescription(description);
        fakeStoreProductDto.setImage(imgUrl);

        System.out.println("Object: " + fakeStoreProductDto);

        ResponseEntity<FakeStoreProductDto> response = restTemplate.exchange(
                "https://fakestoreapi.com/products/" + id,
                HttpMethod.PUT,
                new HttpEntity<>(fakeStoreProductDto),
                FakeStoreProductDto.class
        );
        System.out.println("response:" + response);

        return response.getBody().getProduct();
    }

    @Override
    public  Product deleteProduct(Long id) throws ProductNotFoundException {

        ResponseEntity<FakeStoreProductDto> response = restTemplate.exchange(
                "https://fakestoreapi.com/products/" + id,
                HttpMethod.DELETE,
                null,
                FakeStoreProductDto.class
        );
        System.out.println("response:" + response);

        FakeStoreProductDto fakeStoreProductDto = response.getBody();
        if(fakeStoreProductDto == null) {
            throw new ProductNotFoundException("Product not found with id " + id);
        }


        return fakeStoreProductDto.getProduct();
    }


}
