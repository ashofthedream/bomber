package ashes.of.bomber.carrier.scanner;

import java.lang.invoke.MethodHandles;
import ashes.of.bomber.annotations.LoadTestGroup;
import ashes.of.bomber.annotations.LoadTestSuite;
import ashes.of.bomber.builders.TestGroupBuilder;
import ashes.of.bomber.builders.TestGroupBuilderProvider;
import ashes.of.bomber.builders.TestSuiteBuilderProvider;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.core.type.filter.AssignableTypeFilter;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

@Component
public class TestPackageScanner {
    private static final Logger log = LogManager.getLogger(MethodHandles.lookup().lookupClass());

    public List<Class<?>> findTestGroups(List<String> packages) {
        var scanner = new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AnnotationTypeFilter(LoadTestGroup.class));

        return findClasses(packages, scanner).toList();
    }

    public List<TestGroupBuilder> findTestGroupBuilders(List<String> packages) {
        var scanner = new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AssignableTypeFilter(TestGroupBuilderProvider.class));

        return findClasses(packages, scanner)
                .map(TestPackageScanner::builderFromTestGroupProvider)
                .filter(Objects::nonNull)
                .toList();
    }




    public List<Class<?>> findTestSuites(List<String> packages) {
        var scanner = new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AnnotationTypeFilter(LoadTestSuite.class));

        return findClasses(packages, scanner).toList();
    }

    public List<TestGroupBuilder> findTestSuiteBuilders(List<String> packages) {
        var scanner = new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AssignableTypeFilter(TestSuiteBuilderProvider.class));

        return findClasses(packages, scanner)
                .map(TestPackageScanner::builderFromTestSuiteProvider)
                .filter(Objects::nonNull)
                .toList();
    }

    private Stream<Class<?>> findClasses(List<String> packages, ClassPathScanningCandidateComponentProvider scanner) {
        return packages.stream()
                .map(scanner::findCandidateComponents)
                .flatMap(Collection::stream)
                .map(c -> {
                    try {
                        return Class.forName(c.getBeanClassName());
                    } catch (ClassNotFoundException e) {
                        throw new RuntimeException(e);
                    }
                });
    }


    public static TestGroupBuilder builderFromTestGroupProvider(Class<?> cls) {
        try {
            var provider = (TestGroupBuilderProvider) cls.getConstructor().newInstance();
            return provider.provide();
        } catch (Exception e) {
            log.warn("Can't get TestGroupBuilder from provider: {}", cls.getName(), e);
            return null;
        }
    }



    public static TestGroupBuilder builderFromTestSuiteProvider(Class<?> cls) {
        try {
            var provider = (TestSuiteBuilderProvider) cls.getConstructor().newInstance();

            return new TestGroupBuilder()
                    .addSuite(provider.provide());
        } catch (Exception e) {
            log.warn("Can't get TestGroupBuilder from provider: {}", cls.getName(), e);
            return null;
        }
    }
}
