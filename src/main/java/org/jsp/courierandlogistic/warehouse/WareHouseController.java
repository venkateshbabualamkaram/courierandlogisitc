package org.jsp.courierandlogistic.warehouse;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.jsp.courierandlogistic.warehouse.dto.WareHouseRequest;
import org.jsp.courierandlogistic.warehouse.dto.WareHouseResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api/v1/warehouse")
@AllArgsConstructor
public class WareHouseController {

	private final WareHouseService wareHouseService;
	
	@PreAuthorize("hasRole('ADMIN')")
	@ResponseStatus(HttpStatus.CREATED)
	@PostMapping
	public WareHouseResponse createWareHouse(@RequestBody @Valid WareHouseRequest request) {
		return wareHouseService.createWareHouse(request);
	}
	
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping("/all")
	@ResponseStatus(HttpStatus.CREATED)
	public List<WareHouseResponse> createAllWareHouse(@RequestBody @Valid List<WareHouseRequest> requests){
		return wareHouseService.createAllWareHouse(requests);
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER')")
	@GetMapping
	@ResponseStatus(HttpStatus.OK)
	public List<WareHouseResponse> getAllWareHouse(){
		return wareHouseService.getAllWareHouse();
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER')")
	@GetMapping("/id")
	public WareHouseResponse getWareHouseById(@RequestParam("id") UUID id) {
		return wareHouseService.getWareHouseById(id);
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER')")
	@GetMapping("/location/{location}")
	public WareHouseResponse getWareHouseByLoaction(@PathVariable String location) {
		return wareHouseService.getWareHouseByLocation(location);
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER')")
	@GetMapping("/contact/{contactNumber}")
	public WareHouseResponse getWareHouseByContactNumber(@PathVariable String contactNumber) {
		return wareHouseService.getWareHouseByContactNumber(contactNumber);
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER')")
	@PutMapping("/update/{id}")
	public WareHouseResponse updateWareHouse(@RequestBody @Valid WareHouseRequest request,@PathVariable @NotNull UUID id) {
		return wareHouseService.updateWareHouse(request,id);
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER')")
	@PatchMapping("/update/field/{id}")
	public WareHouseResponse updateWareHouseByFields(@PathVariable @NotNull UUID id,@RequestBody Map<String,Object> map) {
		return wareHouseService.updateWareHouseByFields(id,map);
	}
	
	@PreAuthorize("hasRole('ADMIN')")
	@DeleteMapping
	public String deleteWareHouse(@RequestParam("id") @NotNull UUID id) {
		return wareHouseService.deleteWareHouse(id);
	}
}
