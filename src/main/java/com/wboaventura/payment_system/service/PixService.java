package com.wboaventura.payment_system.service;

import br.com.efi.efisdk.EfiPay;
import br.com.efi.efisdk.exceptions.EfiPayException;
import com.wboaventura.payment_system.dto.PixChargeRequest;
import com.wboaventura.payment_system.exception.PixException;
import com.wboaventura.payment_system.pix.Credentials;
import lombok.RequiredArgsConstructor;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PixService {

    @Value("${efi.pix.chave:}")
    private String chavePixConfigurada;

    @Value("${efi.pix.expiracao:3600}")
    private int tempoExpiracao;

    private String chaveEmCache;

    @Value("${CLIENT_ID}")
    private String clientId;

    @Value("${CLIENT_SECRET}")
    private String clientSecret;

    public JSONObject pixCreateCharge(PixChargeRequest request) {

        JSONObject options = configuringJsonObject();

        JSONObject body= new JSONObject();
        body.put("calendario", new JSONObject().put("expiracao", tempoExpiracao));
        body.put("valor", new JSONObject().put("original", request.valor()));
        body.put("chave", obterChavePixAtiva());

        JSONObject devedor = new JSONObject();
        devedor.put("cpf", request.cpfDevedor());
        devedor.put("nome", request.nomeDevedor());
        body.put("devedor", devedor);

        if (request.solicitacaoPagador() != null && !request.solicitacaoPagador().isBlank()) {
            body.put("solicitacaoPagador", request.solicitacaoPagador());
        }

        if (request.infoAdicionais() != null && !request.infoAdicionais().isEmpty()) {
            JSONArray infoArray = new JSONArray();
            for (PixChargeRequest.InfoAdicionalDTO info : request.infoAdicionais()) {
                infoArray.put(new JSONObject()
                        .put("nome", info.nome())
                        .put("valor", info.valor()));
            }
            body.put("infoAdicionais", infoArray);
        }

        try {

            EfiPay efi = new EfiPay(options);
            JSONObject response = efi.call("pixCreateImmediateCharge", new HashMap<String,String>(), body);

            int idFromJson = response.getJSONObject("loc").getInt("id");
            Map<String, Object> qr = efi.call("pixGenerateQRCode",
                    new HashMap<>(Map.of("id", String.valueOf(idFromJson))),
                    new HashMap<String, Object>());
            response.put("qrcode", qr.get("qrcode"));
            response.put("imagemQrcode", qr.get("imagemQrcode"));

            return response;

        } catch (EfiPayException e) {

            throw new PixException(e.getErrorDescription(), e);

        } catch (Exception e) {

            throw new PixException("Falha na comunicação com a Efí", e);

        }

    }

    private String obterChavePixAtiva() {

        if (chavePixConfigurada != null && !chavePixConfigurada.isBlank()) {
            return chavePixConfigurada;
        }

        if (chaveEmCache != null && !chaveEmCache.isBlank()) {
            return chaveEmCache;
        }

        JSONObject options = configuringJsonObject();

        try {

            EfiPay efi = new EfiPay(options);
            JSONObject listaChaves = efi.call("pixListEvp", new HashMap<>(), new JSONObject());
            JSONArray chaves = listaChaves.getJSONArray("chaves");

            if (!chaves.isEmpty()) {
                chaveEmCache = chaves.getString(0);
                return chaveEmCache;
            }

            JSONObject novaChave = efi.call("pixCreateEvp", new HashMap<>(), new JSONObject());
            chaveEmCache = novaChave.getString("chave");
            return chaveEmCache;

        } catch (EfiPayException e) {

            throw new PixException(e.getErrorDescription(), e);

        } catch (Exception e) {

            throw new PixException("Falha na comunicação com a Efí", e);
        }

    }


    private JSONObject configuringJsonObject() {

        Credentials credentials = new Credentials();

        JSONObject options = new JSONObject();
        options.put("client_id", clientId);
        options.put("client_secret", clientSecret);
        options.put("certificate", credentials.getCertificate());
        options.put("sandbox", credentials.isSandbox());

        return options;

    }


}
