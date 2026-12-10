/*
 * Copyright (C) 2026 FeatJAR-Development-Team
 *
 * This file is part of FeatJAR-formula-analysis-javasmt.
 *
 * formula-analysis-javasmt is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3.0 of the License,
 * or (at your option) any later version.
 *
 * formula-analysis-javasmt is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with formula-analysis-javasmt. If not, see <https://www.gnu.org/licenses/>.
 *
 * See <https://github.com/FeatureIDE/FeatJAR-formula-analysis-javasmt> for further information.
 */
package de.featjar.analysis.javasmt.computation;

import de.featjar.analysis.javasmt.solver.JavaSMTFormula;
import de.featjar.base.computation.Computations;
import de.featjar.base.computation.Dependency;
import de.featjar.base.computation.IComputation;
import de.featjar.base.computation.Progress;
import de.featjar.base.data.Result;
import de.featjar.formula.assignment.ValueAssignmentList;

import java.util.List;
import org.sosy_lab.java_smt.SolverContextFactory.Solvers;

/**
 * Counts the number of valid solutions to a formula.
 *
 * @author Sebastian Krieter
 */
public class ComputeSolution extends AJavaSMTAnalysis<ValueAssignmentList> {
     public static final Dependency<Integer> LIMIT = Dependency.newDependency(Integer.class);

    public ComputeSolution(IComputation<? extends JavaSMTFormula> formula) {
        super(formula, Computations.of(Integer.MAX_VALUE));
    }

    protected ComputeSolution(ComputeSolution other) {
        super(other);
    }

    @Override
    public Result<ValueAssignmentList> compute(List<Object> dependencyList, Progress progress) {
        int limit = LIMIT.get(dependencyList);
        return getCompatibleSolver(dependencyList, Solvers.Z3, Solvers.SMTINTERPOL, Solvers.PRINCESS, Solvers.MATHSAT5)
                .mapResult(solver -> solver.findSolution(limit));
    }
}
