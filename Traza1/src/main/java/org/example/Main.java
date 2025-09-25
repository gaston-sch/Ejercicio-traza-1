package org.example;

import org.example.entidades.*;
import org.example.repos.InMemoryRepository;

import java.time.LocalTime;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        // Inicializar repositorios
        InMemoryRepository<Empresa> empresaRepository = new InMemoryRepository<>();
        System.out.println(" ----------- PROBAMOS EL SISTEMA (DATOS NUEVOS) ----------");

        // Pais
        Pais argentina = Pais.builder()
                .nombre("Argentina")
                .build();

        // Crear Provincia MENDOZA
        Provincia mendoza = Provincia.builder()
                .id(10L)
                .nombre("Mendoza")
                .pais(argentina)
                .build();

        Localidad ciudadMendoza = Localidad.builder()
                .id(11L)
                .nombre("Ciudad de Mendoza")
                .provincia(mendoza)
                .build();

        Domicilio domMza1 = Domicilio.builder()
                .id(12L)
                .calle("San Martin")
                .numero(850)
                .cp(5500)
                .piso(2)
                .nroDpto(3)
                .localidad(ciudadMendoza)
                .build();

        Localidad godoyCruz = Localidad.builder()
                .id(13L)
                .nombre("Godoy Cruz")
                .provincia(mendoza)
                .build();

        Domicilio domMza2 = Domicilio.builder()
                .id(14L)
                .calle("Aristides Villanueva")
                .numero(120)
                .cp(5501)
                .piso(1)
                .nroDpto(1)
                .localidad(godoyCruz)
                .build();

        // Crear Provincia SANTA FE
        Provincia santaFe = Provincia.builder()
                .id(20L)
                .nombre("Santa Fe")
                .pais(argentina)
                .build();

        Localidad rosario = Localidad.builder()
                .id(21L)
                .nombre("Rosario")
                .provincia(santaFe)
                .build();

        Domicilio domSf1 = Domicilio.builder()
                .id(22L)
                .calle("Bv. Orono")
                .numero(2345)
                .cp(2000)
                .piso(7)
                .nroDpto(2)
                .localidad(rosario)
                .build();

        Localidad santaFeCapital = Localidad.builder()
                .id(23L)
                .nombre("Santa Fe Capital")
                .provincia(santaFe)
                .build();

        Domicilio domSf2 = Domicilio.builder()
                .id(24L)
                .calle("Gral. Lopez")
                .numero(999)
                .cp(3000)
                .piso(4)
                .nroDpto(1)
                .localidad(santaFeCapital)
                .build();

        // Crear Sucursales Mendoza
        Sucursal sucMzaCasaMatriz = Sucursal.builder()
                .id(101L)
                .nombre("Casa Matriz Mendoza")
                .horarioApertura(LocalTime.of(8, 30))
                .horarioCierre(LocalTime.of(17, 30))
                .esCasaMatriz(true)
                .domicilio(domMza1)
                .build();

        Sucursal sucMzaGodoyCruz = Sucursal.builder()
                .id(102L)
                .nombre("Sucursal Godoy Cruz")
                .horarioApertura(LocalTime.of(9, 0))
                .horarioCierre(LocalTime.of(18, 0))
                .esCasaMatriz(false)
                .domicilio(domMza2)
                .build();

        // Crear Sucursales Santa Fe
        Sucursal sucRosario = Sucursal.builder()
                .id(201L)
                .nombre("Sucursal Rosario")
                .horarioApertura(LocalTime.of(9, 0))
                .horarioCierre(LocalTime.of(17, 0))
                .esCasaMatriz(true)
                .domicilio(domSf1)
                .build();

        Sucursal sucSantaFe = Sucursal.builder()
                .id(202L)
                .nombre("Sucursal Santa Fe Capital")
                .horarioApertura(LocalTime.of(10, 0))
                .horarioCierre(LocalTime.of(19, 0))
                .esCasaMatriz(false)
                .domicilio(domSf2)
                .build();

        // Crear Empresas nuevas
        Empresa empresa1 = Empresa.builder()
                .nombre("Tech Andina SA")
                .razonSocial("Tech Andina Sociedad Anonima")
                .cuil(30714234567L)
                .sucursales(new HashSet<>(Set.of(sucMzaCasaMatriz, sucMzaGodoyCruz)))
                .build();

        Empresa empresa2 = Empresa.builder()
                .nombre("Litoral Logistica SRL")
                .razonSocial("Litoral Logistica SRL")
                .cuil(30798765432L)
                .sucursales(new HashSet<>(Set.of(sucRosario, sucSantaFe)))
                .build();

        // Vincular sucursales a sus empresas
        sucMzaCasaMatriz.setEmpresa(empresa1);
        sucMzaGodoyCruz.setEmpresa(empresa1);
        sucRosario.setEmpresa(empresa2);
        sucSantaFe.setEmpresa(empresa2);

        // Guardar empresas
        empresaRepository.save(empresa1);
        empresaRepository.save(empresa2);

        //  Listar todo
        System.out.println("Todas las empresas:");
        empresaRepository.findAll().forEach(System.out::println);

        // Buscar por ID (1L)
        empresaRepository.findById(1L)
                .ifPresent(e -> System.out.println("Empresa encontrada por ID 1: " + e));

        //  Buscar por nombre
        List<Empresa> empresasPorNombre = empresaRepository.genericFindByField("nombre", "Tech Andina SA");
        System.out.println("Empresas con nombre 'Tech Andina SA':");
        empresasPorNombre.forEach(System.out::println);

        //  Actualizar (ID 1L)
        Empresa empresaActualizada = Empresa.builder()
                .id(1L)
                .nombre("Tech Andina SA Actualizada")
                .razonSocial("Tech Andina SA Renovada")
                .cuil(30714234567L)
                .sucursales(empresa1.getSucursales())
                .build();

        empresaRepository.genericUpdate(1L, empresaActualizada);
        empresaRepository.findById(1L)
                .ifPresent(e -> System.out.println("Empresa despues de la actualizacion: " + e));

        // Eliminar (ID 1L)
        empresaRepository.genericDelete(1L);
        if (empresaRepository.findById(1L).isEmpty()) {
            System.out.println("La empresa con ID 1 ha sido eliminada.");
        }

        // Restantes
        System.out.println("Todas las empresas despues de la eliminacion:");
        empresaRepository.findAll().forEach(System.out::println);

        //  Mostrar sucursales de una empresa especifica (ID 2L)
        System.out.println("-------------- Mostrar las sucursales de una empresa determinada");
        Long empresaId = 2L;
        Optional<Empresa> empresa = empresaRepository.findById(empresaId);
        if (empresa.isPresent()) {
            System.out.println("Sucursales de la empresa con ID " + empresaId + ":");
            Set<Sucursal> sucursales = empresa.get().getSucursales();
            sucursales.forEach(System.out::println);
        } else {
            System.out.println("Empresa con ID " + empresaId + " no encontrada.");
        }
    }
}
