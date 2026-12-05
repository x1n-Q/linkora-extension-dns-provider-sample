package top.linkora.module.contract;

/** Stable Linkora community module boundary. */
interface ILinkoraModule {
    int protocolVersion();
    String descriptor();
    String call(String request);
}
