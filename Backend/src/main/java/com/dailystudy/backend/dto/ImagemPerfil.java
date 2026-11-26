package com.dailystudy.backend.dto;

import com.dailystudy.backend.validation.ImagemSegura;

public record ImagemPerfil(@ImagemSegura String img_perfil,String banner_perfil) {

}
