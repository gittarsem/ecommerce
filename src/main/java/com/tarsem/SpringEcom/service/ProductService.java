package com.tarsem.SpringEcom.service;

import com.tarsem.SpringEcom.model.Product;
import com.tarsem.SpringEcom.repository.ProductsRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {
    @Autowired
    ProductsRepo productsRepo;


    public List<Product> showAll(){
        return productsRepo.findAll();
    }

    public Product findById(int id){
        return productsRepo.findById(id).orElse(null);
    }


    public Product saveOrUpdateProduct(MultipartFile image, Product product) throws IOException {
        product.setImageName(image.getName());
        product.setImageType(image.getContentType());
        product.setImageData(image.getBytes());
        return productsRepo.save(product);
    }


    public void deleteProduct(int id) {
        productsRepo.deleteById(id);
    }



    public List<Product> searchProducts(String keyword) {return productsRepo.searchProducts(keyword);
    }
}
