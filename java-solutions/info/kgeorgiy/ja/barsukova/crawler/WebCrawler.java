package info.kgeorgiy.ja.barsukova.crawler;

import info.kgeorgiy.java.advanced.crawler.*;

import java.io.IOException;
import java.net.MalformedURLException;
import java.util.*;
import java.util.concurrent.*;

import static java.lang.Integer.parseInt;


public class WebCrawler implements NewCrawler {
    private final Downloader downloader;
    private final int perHost;
    private final ExecutorService downloaders;
    private final ExecutorService extractors;
    private final ConcurrentMap<String, Semaphore> semaphores = new ConcurrentHashMap<>();


    public WebCrawler(Downloader downloader, int downloaders, int extractors, int perHost) {
        this.downloader = downloader;
        this.perHost = perHost;
        this.downloaders = Executors.newFixedThreadPool(downloaders);
        this.extractors = Executors.newFixedThreadPool(extractors);
    }

    @Override
    public Result download(String url, int depthMax, List<String> excludes) {
        Queue<String> queueUrl = new ConcurrentLinkedQueue<>();
        Map<String, IOException> errors = new ConcurrentHashMap<>();
        Set<String> result = ConcurrentHashMap.newKeySet();
        Set<String> usedLinks = ConcurrentHashMap.newKeySet();
        queueUrl.add(url);
        usedLinks.add(url);

        for (int curDepth = 1; curDepth <= depthMax; curDepth++) {
            Phaser phaser = new Phaser(1);
            Queue<String> nextLevel = new ConcurrentLinkedQueue<>();
            for (String curUrl : queueUrl) {
                runCurUrl(curUrl, curDepth, depthMax, phaser, excludes, nextLevel, errors, result, usedLinks);
            }
            phaser.arriveAndAwaitAdvance();
            queueUrl = nextLevel;
        }

        return new Result(new ArrayList<>(result), errors);
    }

    private void runCurUrl(String url, int depth, int depthMax, Phaser phaser, List<String> excludes, Queue<String> nextLevel, Map<String, IOException> errors,Set<String> result, Set<String> usedLinks){
        phaser.register();
        downloaders.submit(() -> {
            try {
                String host;
                try {
                    host = URLUtils.getHost(url);
                } catch (MalformedURLException e) {
                    errors.put(url, e);
                    return;
                }
                if (isExclude(host, excludes)) {
                    return;
                }

                Semaphore semaphore = semaphores.computeIfAbsent(host, h -> new Semaphore(perHost, true));
                try {
                    semaphore.acquire();
                    try {
                        Document doc = downloader.download(url);
                        result.add(url);
                        if (depth < depthMax) {
                            phaser.register();
                            extractors.submit(() -> {
                                try {
                                    List<String> nextLinks = doc.extractLinks();
                                    for (String link : nextLinks) {
                                        if (usedLinks.add(link)) {
                                            nextLevel.add(link);
                                        }
                                    }
                                } catch (IOException e) {
                                    errors.put(url, e);
                                } finally {
                                    phaser.arrive();
                                }
                            });
                        }
                    } catch (IOException e) {
                        errors.put(url, e);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    semaphore.release();
                }
            } finally {
                phaser.arrive();
            }
        });

    }

    private boolean isExclude(String url, List<String> excludes) {
        for (String exclude : excludes) {
            if (url.contains(exclude)) {
                return true;
            }
        }
        return false;
    }


    @Override
    public void close() {
        //note -- use close()
        downloaders.shutdownNow();
        extractors.shutdownNow();
    }

    public static void main(String[] args) {
        //note -- забыли еще условия (напр., слишком мало аргументов)
        if (args == null || args.length != 5) {
            System.err.println("Usage:\njava WebCrawler url [depth [downloads [extractors [perHost]]]]");
            return;
        }

        try (Crawler crawler = new WebCrawler(new CachingDownloader(1), parseInt(args[2]), parseInt(args[3]), parseInt(args[4]))) {
            crawler.download(args[0], parseInt(args[1]));
        } catch (IOException e) {
            System.err.println("Crawler end with error:" + e);
        }
    }
}