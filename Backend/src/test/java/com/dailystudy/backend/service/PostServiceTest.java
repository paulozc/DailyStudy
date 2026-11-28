package com.dailystudy.backend.service;

import com.dailystudy.backend.dto.EditarPostDTO;
import com.dailystudy.backend.model.Post;
import com.dailystudy.backend.repository.CurtidaRepository;
import com.dailystudy.backend.repository.PostRepository;
import com.dailystudy.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {

    @Mock
    IndexadorService indexadorService;
    @Mock
    PostRepository postRepository;
    @Mock
    UsuarioRepository usuarioRepository;
    @Mock
    CurtidaRepository curtidaRepository;

    @InjectMocks
    PostService postService;

    private Post postComImagem() {
        Post post = new Post();
        post.setId("p1");
        post.setAutorId(1L);
        post.setContent("texto antigo");
        post.setMediaUrl("https://exemplo.test/o/imagem-atual");
        return post;
    }

    @Test
    void editarPost_semMediaUrl_mantemAImagemAtual() {
        // preparar: o repository devolve o post e o save devolve o que recebeu
        Post post = postComImagem();
        when(postRepository.findById("p1")).thenReturn(Optional.of(post));
        when(postRepository.save(any(Post.class))).thenAnswer(inv -> inv.getArgument(0));

        // executar: edição só do texto, sem mediaUrl (como o frontend faz hoje)
        Post editado = postService.editarPost("p1", new EditarPostDTO("texto novo", null), 1L);

        // verificar: a imagem continua a mesma
        assertThat(editado.getMediaUrl()).isEqualTo("https://exemplo.test/o/imagem-atual");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void editarPost_comMediaUrlEmBranco_removeAImagem(String mediaUrlEmBranco) {
        Post post = postComImagem();
        when(postRepository.findById("p1")).thenReturn(Optional.of(post));
        when(postRepository.save(any(Post.class))).thenAnswer(inv -> inv.getArgument(0));

        Post editado = postService.editarPost("p1", new EditarPostDTO("texto novo", mediaUrlEmBranco), 1L);

        assertThat(editado.getMediaUrl()).isNull();
    }

    @Test
    void editarPost_comMediaUrlNova_trocaAImagem() {
        Post post = postComImagem();
        when(postRepository.findById("p1")).thenReturn(Optional.of(post));
        when(postRepository.save(any(Post.class))).thenAnswer(inv -> inv.getArgument(0));

        Post editado = postService.editarPost("p1", new EditarPostDTO("texto novo", "https://exemplo.test/o/imagem-nova"), 1L);

        assertThat(editado.getMediaUrl()).isEqualTo("https://exemplo.test/o/imagem-nova");
    }

    @Test
    void editarPost_atualizaConteudoEDataEdicao() {
        Post post = postComImagem();
        when(postRepository.findById("p1")).thenReturn(Optional.of(post));
        when(postRepository.save(any(Post.class))).thenAnswer(inv -> inv.getArgument(0));

        Post editado = postService.editarPost("p1", new EditarPostDTO("texto novo", null), 1L);

        assertThat(editado.getContent()).isEqualTo("texto novo");
        assertThat(editado.getDataEdicao()).isNotNull();
    }
}
