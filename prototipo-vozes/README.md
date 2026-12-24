# Protótipo: quem falou

App separado do Tawk para responder duas perguntas antes de decidir: quanto tempo leva no Moto g54 e quanto acerta em uma reunião de verdade.

- Separa as vozes no celular, com [sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx): pyannote segmentation 3.0 para achar as falas e WeSpeaker CAM++ para comparar as vozes.
- Trabalha em blocos de três minutos, para a memória não crescer com a duração, e depois liga a mesma pessoa entre os blocos (`Agrupar.kt`).
- Não tem permissão de internet. O áudio fica em arquivo temporário e é apagado ao fechar.

O motor e os modelos não ficam no Git: a CI baixa e confere a soma de cada um. Esta branch não vai para a `main`.
