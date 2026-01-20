package com.tarsem.SpringEcom.controller;

import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.tarsem.SpringEcom.model.Product;
import com.tarsem.SpringEcom.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.List;


@RestController
@CrossOrigin(origins = "http://localhost:5173")
@RequestMapping("/api")
public class ProductsController {

    @Autowired
    ProductService productService;

    @ResponseBody
    @GetMapping("/products")
    public List<Product> showAll(){
        return productService.showAll();
    }

    @ResponseBody
    @GetMapping("/product/{id}")
    public Product showById(@PathVariable int id){
        return productService.findById(id);
    }

    @PostMapping(
            value = "/product",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<Product> addProduct(
            @RequestPart("product") String productJson,
            @RequestPart("imageFile") MultipartFile imageFile
    ) throws IOException {

        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());

        Product product = mapper.readValue(productJson, Product.class);

        Product savedProduct = productService.saveOrUpdateProduct(imageFile, product);
        return new ResponseEntity<>(savedProduct, HttpStatus.CREATED);
    }


    @ResponseBody
    @GetMapping("/product/{id}/image")
    public ResponseEntity<byte[]> showImage(@PathVariable int id){
        Product product=productService.findById(id);
        return new ResponseEntity<>(product.getImageData(),HttpStatus.OK);
    }

    @ResponseBody
    @PutMapping("product/{id}")
    public ResponseEntity<Product> updateProduct(
            @PathVariable int id,
            @RequestPart("product") String productJson,
            @RequestPart("imageFile") MultipartFile imageFile
    ) throws IOException {

        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());

        Product product = mapper.readValue(productJson, Product.class);

        Product savedProduct = productService.saveOrUpdateProduct(imageFile, product);
        return new ResponseEntity<>(savedProduct, HttpStatus.CREATED);
    }

    @DeleteMapping("/product/{id}")
    public ResponseEntity<String> deleteProduct(@PathVariable int id){
        Product product=productService.findById(id);
        if(product!=null) {
            productService.deleteProduct(id);
            return new ResponseEntity<>("Deleted",HttpStatus.CREATED);
        }
        else {
            return new ResponseEntity<>("failed",HttpStatus.NOT_FOUND);
        }

    }

    @GetMapping("/products/search")
    public List<Product> searchProduct(@RequestParam String keyword){
        System.out.println("Search with "+keyword);
        return productService.searchProducts(keyword);

    }



}
