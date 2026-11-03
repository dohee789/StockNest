package dev.stocknest.service;

import dev.stocknest.model.dto.KakaoDTO;
import dev.stocknest.model.dto.TokenResponseDTO;
import dev.stocknest.model.entity.Kakao;

public interface KakaoService {

	KakaoDTO getUserInfo(String accessToken);

	Kakao findById(String id);

	String getAccessToken(String authorizeCode);

	TokenResponseDTO loginWithKakao(String code);
}