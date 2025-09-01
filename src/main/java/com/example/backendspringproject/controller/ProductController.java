package com.example.backendspringproject.controller;

import com.example.backendspringproject.dto.ErrorDto;
import com.example.backendspringproject.exceptions.ProductNotFoundException;
import com.example.backendspringproject.models.Product;
import com.example.backendspringproject.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class ProductController {



    private ProductService productService;

    public ProductController(@Qualifier("selfProductService") ProductService productService) {
        this.productService = productService;
    }
    //CRUD Apis around product

    //    @RequestMapping(value = "/products", method = RequestMethod.POST)
    @PostMapping("/products")
    public ResponseEntity<Product> createProduct(@RequestBody Product product) {
       Product p = productService.createProduct(
               product.getId(),
               product.getTitle(),
               product.getDescription(),
               product.getPrice(),
               product.getCategory().getTitle(),
               product.getImageUrl()
       );
       return new ResponseEntity<>(p, HttpStatus.CREATED);

    }

    //    @RequestMapping(value = "/products/{id}", method = RequestMethod.GET)
    @GetMapping("/products/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable("id") Long id) throws ProductNotFoundException {
        Product p = productService.getSingleProduct(id);


        return new ResponseEntity<>(p, HttpStatus.OK);

    }

    @GetMapping("/products")
    public ResponseEntity<Page<Product>> getAllProducts(@RequestParam("pageNumber")int pageNumber, @RequestParam("pageSize")int pageSize , @RequestParam("fieldName")String fieldName, @RequestParam("sortOrder")String sortOrder ) throws ProductNotFoundException {
        Page<Product> products;
        if (sortOrder == null || sortOrder.equals("asc")) {
            products = productService.getAllProducts(pageNumber, pageSize, fieldName, true);
        } else {
            products = productService.getAllProducts(pageNumber, pageSize, fieldName, false);
        }
        return new ResponseEntity<>(products, HttpStatus.OK);

    }
    //    public ResponseEntity<List<Product>> getAllProducts(){
//        ResponseEntity<List<Product>> prodList = new ResponseEntity<>(productService.getAllProducts(), HttpStatus.OK);
//        return prodList;
//    }


    @PutMapping("/products/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable("id") Long id, @RequestBody Product product) throws ProductNotFoundException {
        Product dataSent = productService.updateProduct(
                id,
                product.getTitle(),
                product.getDescription(),
                product.getPrice(),
                product.getCategory().getTitle(),
                product.getImageUrl()
        );


        return new ResponseEntity<>(dataSent, HttpStatus.OK);
    }

    @DeleteMapping("/products/{id}")
    public ResponseEntity<Product> deleteProduct(@PathVariable("id") Long id) throws ProductNotFoundException {

        Product deleteData =  productService.deleteProduct(id);
        return new ResponseEntity<>(deleteData, HttpStatus.OK);
    }



}
